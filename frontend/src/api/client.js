const BASE = '/api';

async function request(path, options = {}) {
  const res = await fetch(BASE + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok || data.error) {
    throw new Error(data.message || `HTTP ${res.status}`);
  }
  return data;
}

export const api = {
  listUsers:    ()              => request('/users'),
  startProcess: (body)          => request('/process/start',    { method: 'POST', body: JSON.stringify(body) }),
  listTasks:    (userId)        => request('/process/tasks?userId=' + encodeURIComponent(userId)),
  complete:     (body)          => request('/process/complete', { method: 'POST', body: JSON.stringify(body) }),
  myApps:       (userId)        => request('/process/my?userId=' + encodeURIComponent(userId))
};

export const ROLE_LABEL = {
  ROLE_EMPLOYEE: '员工',
  ROLE_MANAGER:  '部门经理',
  ROLE_FINANCE:  '财务',
  ROLE_HR:       'HR'
};
