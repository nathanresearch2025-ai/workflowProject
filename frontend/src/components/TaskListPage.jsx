import { useCallback, useEffect, useState } from 'react';
import { api, ROLE_LABEL } from '../api/client.js';
import { toast } from './Toast.jsx';

export default function TaskListPage({ user }) {
  const [tasks, setTasks] = useState([]);

  const load = useCallback(async () => {
    try {
      setTasks(await api.listTasks(user.userId));
    } catch (e) {
      toast('错误: ' + e.message);
    }
  }, [user.userId]);

  useEffect(() => { load(); }, [load]);

  async function handle(taskId, approved) {
    const comment = window.prompt(approved ? '审批意见 (通过)' : '审批意见 (驳回)') || '';
    try {
      const d = await api.complete({ taskId, userId: user.userId, approved, comment });
      toast(d.message);
      load();
    } catch (e) {
      toast('错误: ' + e.message);
    }
  }

  if (user.role === 'ROLE_EMPLOYEE') {
    return (
      <div className="card">
        <h2>待办任务</h2>
        <div className="deny">员工角色无审批待办,请切换为李四 / 王五 / 赵六。</div>
      </div>
    );
  }

  return (
    <div className="card">
      <h2>{ROLE_LABEL[user.role]} 待办任务 ({tasks.length})</h2>
      <button className="btn-ghost" style={{ marginBottom: 10 }} onClick={load}>刷新</button>
      {tasks.length === 0 ? (
        <div className="empty">暂无待办</div>
      ) : (
        <table>
          <thead>
            <tr>
              <th>流程ID</th><th>当前节点</th><th>发起人</th>
              <th>金额</th><th>事由</th><th>提交时间</th><th>操作</th>
            </tr>
          </thead>
          <tbody>
            {tasks.map(t => (
              <tr key={t.taskId}>
                <td>{t.processInstanceId}</td>
                <td>{t.taskName}</td>
                <td>{t.applicantName}({t.applicant})</td>
                <td>¥ {t.money}</td>
                <td>{t.reason}</td>
                <td>{t.createTime ? new Date(t.createTime).toLocaleString() : ''}</td>
                <td>
                  <div className="actions">
                    <button className="btn-success" onClick={() => handle(t.taskId, true)}>通过</button>
                    <button className="btn-danger"  onClick={() => handle(t.taskId, false)}>驳回</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
