"use client";
import { useEffect, useState } from "react";
import { AppShell } from "@/components/layout/AppShell";
import { Table, Thead, Tbody, Th, Td, Tr } from "@/components/ui/Table";
import { api } from "@/lib/api";
import { formatDate } from "@/lib/utils";
import type { AuditLog } from "@/types";

export default function AuditPage() {
  const [logs, setLogs] = useState<AuditLog[]>([]);

  useEffect(() => { api.audit.list().then(setLogs).catch(() => {}); }, []);

  return (
    <AppShell title="Audit Logs">
      <p className="text-sm text-muted-foreground mb-6">{logs.length} event{logs.length !== 1 ? "s" : ""}</p>
      <Table>
        <Thead>
          <tr>
            <Th>Timestamp</Th>
            <Th>Entity</Th>
            <Th>Entity ID</Th>
            <Th>Action</Th>
            <Th>Actor</Th>
          </tr>
        </Thead>
        <Tbody>
          {logs.map((log) => (
            <Tr key={log.id}>
              <Td className="text-muted-foreground whitespace-nowrap">{formatDate(log.timestamp)}</Td>
              <Td>{log.entityType}</Td>
              <Td className="font-mono text-xs text-muted-foreground">{log.entityId.slice(0, 8)}…</Td>
              <Td>
                <span className="font-medium text-foreground">{log.action}</span>
              </Td>
              <Td className="font-mono text-xs text-muted-foreground">{log.actor.slice(0, 8)}…</Td>
            </Tr>
          ))}
          {logs.length === 0 && (
            <Tr><Td colSpan={5} className="text-center text-muted-foreground py-8">No audit events recorded.</Td></Tr>
          )}
        </Tbody>
      </Table>
    </AppShell>
  );
}
