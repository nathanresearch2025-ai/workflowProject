import { useState } from 'react';
import { api } from '../api/client.js';
import { toast } from './Toast.jsx';

export default function ApplyPage({ user, onSubmitted }) {
  const [amount, setAmount] = useState('100');
  const [reason, setReason] = useState('购买技术书籍');
  const [loading, setLoading] = useState(false);

  if (user.role !== 'ROLE_EMPLOYEE') {
    return (
      <div className="card">
        <h2>发起报销</h2>
        <div className="deny">当前账号 [{user.name}] 不是员工角色,无法发起报销。请切换为「张三」。</div>
      </div>
    );
  }

  async function submit() {
    if (!amount || Number(amount) <= 0) {
      toast('请输入大于 0 的金额');
      return;
    }
    setLoading(true);
    try {
      const d = await api.startProcess({
        userId: user.userId,
        amount: Number(amount),
        reason
      });
      toast(`${d.message} (流程ID: ${d.processInstanceId})`);
      onSubmitted && onSubmitted();
    } catch (e) {
      toast('错误: ' + e.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="card">
      <h2>发起报销申请</h2>
      <label>报销金额 (元)</label>
      <input type="number" value={amount} onChange={e => setAmount(e.target.value)} />
      <label>报销事由</label>
      <textarea value={reason} onChange={e => setReason(e.target.value)} />
      <div style={{ marginTop: 14 }}>
        <button className="btn-primary" disabled={loading} onClick={submit}>
          {loading ? '提交中...' : '提交申请'}
        </button>
      </div>
    </div>
  );
}
