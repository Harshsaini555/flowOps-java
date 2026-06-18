import type { AuthResponse, AuditLog, Notification, User, Workflow, WorkflowInstance } from "@/types";

const BASE = "/api";

function getToken(): string | null {
  if (typeof window === "undefined") return null;
  return localStorage.getItem("accessToken");
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const token = getToken();
  const headers: HeadersInit = {
    "Content-Type": "application/json",
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...init.headers,
  };
  const res = await fetch(`${BASE}${path}`, { ...init, headers });
  if (!res.ok) {
    const err = await res.json();
    throw new Error(err.message ?? "Request failed");
  }
  return res.status === 204 ? (null as T) : res.json();
}

export const api = {
  auth: {
    login: (email: string, password: string) =>
      request<AuthResponse>("/auth/login", { method: "POST", body: JSON.stringify({ email, password }) }),
    register: (body: object) =>
      request<AuthResponse>("/auth/register", { method: "POST", body: JSON.stringify(body) }),
    refresh: (refreshToken: string) =>
      request<AuthResponse>("/auth/refresh", { method: "POST", body: JSON.stringify({ refreshToken }) }),
  },
  users: {
    list: () => request<User[]>("/users"),
    assignRole: (userId: string, role: string) =>
      request<User>("/users/role", { method: "PATCH", body: JSON.stringify({ userId, role }) }),
  },
  workflows: {
    list: () => request<Workflow[]>("/workflows"),
    get: (id: string) => request<Workflow>(`/workflows/${id}`),
    create: (name: string, description?: string) =>
      request<Workflow>("/workflows", { method: "POST", body: JSON.stringify({ name, description }) }),
  },
  instances: {
    list: () => request<WorkflowInstance[]>("/instances"),
    start: (workflowId: string) =>
      request<WorkflowInstance>("/instances/start", { method: "POST", body: JSON.stringify({ workflowId }) }),
    approve: (id: string) => request<WorkflowInstance>(`/instances/${id}/approve`, { method: "POST" }),
    reject: (id: string) => request<WorkflowInstance>(`/instances/${id}/reject`, { method: "POST" }),
    complete: (id: string) => request<WorkflowInstance>(`/instances/${id}/complete`, { method: "POST" }),
  },
  audit: {
    list: () => request<AuditLog[]>("/audit"),
  },
  notifications: {
    list: () => request<Notification[]>("/notifications"),
    markRead: (id: string) => request<Notification>(`/notifications/${id}/read`, { method: "PATCH" }),
  },
};
