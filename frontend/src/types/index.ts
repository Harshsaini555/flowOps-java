export type Role = "ADMIN" | "MANAGER" | "EMPLOYEE";
export type WorkflowState = "DRAFT" | "PENDING" | "MANAGER_APPROVED" | "HR_APPROVED" | "REJECTED" | "COMPLETED";
export type InstanceStatus = "ACTIVE" | "COMPLETED" | "REJECTED";

export interface User {
  id: string;
  tenantId: string;
  firstName: string;
  lastName: string;
  email: string;
  role: Role;
  createdAt: string;
}

export interface Workflow {
  id: string;
  tenantId: string;
  name: string;
  description?: string;
  createdBy: string;
  createdAt: string;
}

export interface WorkflowInstance {
  id: string;
  workflowId: string;
  initiatedBy: string;
  currentState: WorkflowState;
  status: InstanceStatus;
  createdAt: string;
}

export interface AuditLog {
  id: string;
  tenantId: string;
  entityType: string;
  entityId: string;
  action: string;
  actor: string;
  timestamp: string;
}

export interface Notification {
  id: string;
  tenantId: string;
  recipientId: string;
  title: string;
  message: string;
  readStatus: boolean;
  createdAt: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
}
