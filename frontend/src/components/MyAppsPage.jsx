import { useCallback, useEffect, useState } from 'react';
import { api } from '../api/client.js';
import { toast } from './Toast.jsx';

function StatusTag({ status }) {
  if (status === '已通过') return <span className="tag tag-approved">已通过</span>;
  if (status === '已驳回') return <span className="tag tag-rejected">已驳回</span>;
  return <span className="tag tag-processing">{status}</span>;
}

export default function MyAppsPage({ user }) {
  const [list, setList] = useState([]);

  const load = useCallback(async () => {
    try {
      setList(await api.myApps(user.userId));
    } catch (e) {
      toast('错误: ' + e.message);
    }
  }, [user.userId]);

  useEffect(() => { load(); }, [load]);

  return (
    <div className="card">
      <h2>我的申请历史 ({list.length})</h2>
      <button className="btn-ghost" style={{ marginBottom: 10 }} onClick={load}>刷新</button>
      {list.length === 0 ? (
        <div className="empty">还没有提交过申请</div>
      ) : (
        <table>
          <thead>
            <tr><th>ID</th><th>金额</th><th>事由</th><th>状态</th><th>流程ID</th><th>提交时间</th></tr>
          </thead>
          <tbody>
            {list.map(r => (
              <tr key={r.id}>
                <td>{r.id}</td>
                <td>¥ {r.money}</td>
                <td>{r.reason}</td>
                <td><StatusTag status={r.status} /></td>
                <td>{r.procInsId}</td>
                <td>{r.createTime ? new Date(r.createTime).toLocaleString() : ''}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
