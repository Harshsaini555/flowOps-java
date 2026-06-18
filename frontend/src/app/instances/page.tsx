"use client";
import { useEffect, useState } from "react";
import { AppShell } from "@/components/layout/AppShell";
import { Button } from "@/components/ui/Button";
import { Badge } from "@/components/ui/Badge";
import { Table, Thead, Tbody, Th, Td, Tr } from "@/components/ui/Table";
import { api } from "@/lib/api";
import { formatDate, stateColor } from "@/lib/utils";
import type { Workflow, WorkflowInstance } from "@/types";

export default function InstancesPage() {
  const [instances, setInstances] = useState<WorkflowInstance[]>([]);
  const [workflows, setWorkflows] = useState<Workflow[]>([]);

  const load = () =>
    Promise.all([api.instances.list(), api.workflows.list()])
      .then(([inst, wf]) => { setInstances(inst); setWorkflows(wf); })
      .catch(() => {});

  useEffect(() => { load(); }, []);

  const workflowName = (id: string) => workflows.find((w) => w.id === id)?.name ?? id.slice(0, 8);

  const action = async (fn: () => Promise<unknown>) => { try { await fn(); load(); } catch {} };

  return (
    <AppShell title="Workflow Instances">
      <div className="flex items-center justify-between mb-6">
        <p className="text-sm text-muted-foreground">{instances.length} instance{instances.length !== 1 ? "s" : ""}</p>
        <Button size="sm" onClick={() => {
          const id = workflows[0]?.id;
          if (id) action(() => api.instances.start(id));
        }}>
          Start Instance
        </Button>
      </div>

      <Table>
        <Thead>
          <tr>
            <Th>Workflow</Th>
            <Th>State</Th>
            <Th>Status</Th>
            <Th>Created</Th>
            <Th>Actions</Th>
          </tr>
        </Thead>
        <Tbody>
          {instances.map((i) => (
            <Tr key={i.id}>
              <Td className="font-medium">{workflowName(i.workflowId)}</Td>
              <Td><Badge label={i.currentState} className={stateColor(i.currentState)} /></Td>
              <Td><Badge label={i.status} className={stateColor(i.status)} /></Td>
              <Td className="text-muted-foreground">{formatDate(i.createdAt)}</Td>
              <Td>
                {i.status === "ACTIVE" && (
                  <div className="flex gap-2">
                    {(i.currentState === "PENDING" || i.currentState === "MANAGER_APPROVED") && (
                      <Button size="sm" variant="outline" onClick={() => action(() => api.instances.approve(i.id))}>
                        Approve
                      </Button>
                    )}
                    {i.currentState === "HR_APPROVED" && (
                      <Button size="sm" variant="outline" onClick={() => action(() => api.instances.complete(i.id))}>
                        Complete
                      </Button>
                    )}
                    {(i.currentState === "PENDING" || i.currentState === "MANAGER_APPROVED") && (
                      <Button size="sm" variant="destructive" onClick={() => action(() => api.instances.reject(i.id))}>
                        Reject
                      </Button>
                    )}
                  </div>
                )}
              </Td>
            </Tr>
          ))}
          {instances.length === 0 && (
            <Tr><Td colSpan={5} className="text-center text-muted-foreground py-8">No instances found.</Td></Tr>
          )}
        </Tbody>
      </Table>
    </AppShell>
  );
}
