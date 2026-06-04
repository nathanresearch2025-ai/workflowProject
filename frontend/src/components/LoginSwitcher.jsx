import { ROLE_LABEL } from '../api/client.js';

export default function LoginSwitcher({ users, currentId, onChange, currentUser }) {
  return (
    <div className="login-box">
      <span>当前登录:</span>
      <select value={currentId} onChange={e => onChange(e.target.value)}>
        {users.map(u => (
          <option key={u.userId} value={u.userId}>
            {u.name} ({ROLE_LABEL[u.role]})
          </option>
        ))}
      </select>
      {currentUser && <span className="role-tag">{ROLE_LABEL[currentUser.role]}</span>}
    </div>
  );
}
