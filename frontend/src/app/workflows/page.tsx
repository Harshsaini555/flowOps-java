"use client";
import { useEffect, useState } from "react";
import { AppShell } from "@/components/layout/AppShell";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/Card";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Table, Thead, Tbody, Th, Td, Tr } from "@/components/ui/Table";
import { api } from "@/lib/api";
import { formatDate } from "@/lib/utils";
import type { Workflow } from "@/types";

export default function WorkflowsPage() {
  const [workflows, setWorkflows] = useState<Workflow[]>([]);
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [creating, setCreating] = useState(false);
  const [showForm, setShowForm] = useState(false);

  const load = () => api.workflows.list().then(setWorkflows).catch(() => {});

  useEffect(() => { load(); }, []);

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    setCreating(true);
    try {
      await api.workflows.create(name, description);
      setName("");
      setDescription("");
      setShowForm(false);
      load();
    } catch {}
    finally { setCreating(false); }
  };

  return (
    <AppShell title="Workflows">
      <div className="flex items-center justify-between mb-6">
        <p className="text-sm text-muted-foreground">{workflows.length} workflow{workflows.length !== 1 ? "s" : ""}</p>
        <Button size="sm" onClick={() => setShowForm(!showForm)}>
          {showForm ? "Cancel" : "New Workflow"}
        </Button>
      </div>

      {showForm && (
        <Card className="mb-6">
          <CardHeader><CardTitle>Create Workflow</CardTitle></CardHeader>
          <CardContent>
            <form onSubmit={handleCreate} className="flex flex-col gap-4 max-w-md">
              <Input label="Name" value={name} onChange={(e) => setName(e.target.value)} required />
              <Input label="Description" value={description} onChange={(e) => setDescription(e.target.value)} />
              <Button type="submit" disabled={creating} size="sm">
                {creating ? "Creating…" : "Create"}
              </Button>
            </form>
          </CardContent>
        </Card>
      )}

      <Table>
        <Thead>
          <tr>
            <Th>Name</Th>
            <Th>Description</Th>
            <Th>Created</Th>
          </tr>
        </Thead>
        <Tbody>
          {workflows.map((w) => (
            <Tr key={w.id}>
              <Td className="font-medium">{w.name}</Td>
              <Td className="text-muted-foreground">{w.description ?? "—"}</Td>
              <Td className="text-muted-foreground">{formatDate(w.createdAt)}</Td>
            </Tr>
          ))}
          {workflows.length === 0 && (
            <Tr><Td colSpan={3} className="text-center text-muted-foreground py-8">No workflows created yet.</Td></Tr>
          )}
        </Tbody>
      </Table>
    </AppShell>
  );
}
