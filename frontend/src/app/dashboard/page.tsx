"use client";
import { useEffect, useState } from "react";
import { AppShell } from "@/components/layout/AppShell";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/Card";
import { api } from "@/lib/api";
import type { WorkflowInstance, Workflow, Notification } from "@/types";

export default function DashboardPage() {
  const [instances, setInstances] = useState<WorkflowInstance[]>([]);
  const [workflows, setWorkflows] = useState<Workflow[]>([]);
  const [notifications, setNotifications] = useState<Notification[]>([]);

  useEffect(() => {
    Promise.all([api.instances.list(), api.workflows.list(), api.notifications.list()])
      .then(([inst, wf, notif]) => {
        setInstances(inst);
        setWorkflows(wf);
        setNotifications(notif);
      })
      .catch(() => {});
  }, []);

  const active = instances.filter((i) => i.status === "ACTIVE").length;
  const completed = instances.filter((i) => i.status === "COMPLETED").length;
  const unread = notifications.filter((n) => !n.readStatus).length;

  const stats = [
    { label: "Total Workflows", value: workflows.length },
    { label: "Active Instances", value: active },
    { label: "Completed", value: completed },
    { label: "Unread Notifications", value: unread },
  ];

  return (
    <AppShell title="Dashboard">
      <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        {stats.map((s) => (
          <Card key={s.label}>
            <CardHeader>
              <CardTitle className="text-xs font-medium text-muted-foreground">{s.label}</CardTitle>
            </CardHeader>
            <CardContent>
              <p className="text-3xl font-semibold text-foreground">{s.value}</p>
            </CardContent>
          </Card>
        ))}
      </div>

      <div className="mt-6">
        <Card>
          <CardHeader>
            <CardTitle>Recent Instances</CardTitle>
          </CardHeader>
          <CardContent>
            {instances.length === 0 ? (
              <p className="text-sm text-muted-foreground">No instances yet.</p>
            ) : (
              <ul className="divide-y divide-border">
                {instances.slice(0, 5).map((i) => (
                  <li key={i.id} className="flex items-center justify-between py-3">
                    <span className="text-sm text-foreground font-mono text-xs">{i.id.slice(0, 8)}…</span>
                    <span className="text-xs text-muted-foreground">{i.currentState}</span>
                    <span className="text-xs text-muted-foreground">{i.status}</span>
                  </li>
                ))}
              </ul>
            )}
          </CardContent>
        </Card>
      </div>
    </AppShell>
  );
}
