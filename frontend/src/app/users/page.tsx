"use client";
import { useEffect, useState } from "react";
import { AppShell } from "@/components/layout/AppShell";
import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Table, Thead, Tbody, Th, Td, Tr } from "@/components/ui/Table";
import { api } from "@/lib/api";
import { formatDate } from "@/lib/utils";
import type { Role, User } from "@/types";

const ROLES: Role[] = ["ADMIN", "MANAGER", "EMPLOYEE"];
const roleColor: Record<Role, string> = {
  ADMIN: "bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400",
  MANAGER: "bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400",
  EMPLOYEE: "bg-zinc-100 text-zinc-700 dark:bg-zinc-800 dark:text-zinc-300",
};

export default function UsersPage() {
  const [users, setUsers] = useState<User[]>([]);
  const [editing, setEditing] = useState<string | null>(null);

  const load = () => api.users.list().then(setUsers).catch(() => {});

  useEffect(() => { load(); }, []);

  const assignRole = async (userId: string, role: Role) => {
    try { await api.users.assignRole(userId, role); load(); setEditing(null); } catch {}
  };

  return (
    <AppShell title="Users">
      <p className="text-sm text-muted-foreground mb-6">{users.length} user{users.length !== 1 ? "s" : ""}</p>
      <Table>
        <Thead>
          <tr>
            <Th>Name</Th>
            <Th>Email</Th>
            <Th>Role</Th>
            <Th>Joined</Th>
            <Th>Actions</Th>
          </tr>
        </Thead>
        <Tbody>
          {users.map((u) => (
            <Tr key={u.id}>
              <Td className="font-medium">{u.firstName} {u.lastName}</Td>
              <Td className="text-muted-foreground">{u.email}</Td>
              <Td>
                {editing === u.id ? (
                  <div className="flex gap-1">
                    {ROLES.map((r) => (
                      <Button key={r} size="sm" variant="outline" onClick={() => assignRole(u.id, r)}>
                        {r}
                      </Button>
                    ))}
                    <Button size="sm" variant="ghost" onClick={() => setEditing(null)}>Cancel</Button>
                  </div>
                ) : (
                  <Badge label={u.role} className={roleColor[u.role]} />
                )}
              </Td>
              <Td className="text-muted-foreground">{formatDate(u.createdAt)}</Td>
              <Td>
                {editing !== u.id && (
                  <Button size="sm" variant="ghost" onClick={() => setEditing(u.id)}>Change Role</Button>
                )}
              </Td>
            </Tr>
          ))}
          {users.length === 0 && (
            <Tr><Td colSpan={5} className="text-center text-muted-foreground py-8">No users found.</Td></Tr>
          )}
        </Tbody>
      </Table>
    </AppShell>
  );
}
