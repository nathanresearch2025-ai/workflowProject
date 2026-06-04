import { useEffect, useMemo, useState } from 'react';
import { api } from './api/client.js';
import LoginSwitcher from './components/LoginSwitcher.jsx';
import ApplyPage from './components/ApplyPage.jsx';
import TaskListPage from './components/TaskListPage.jsx';
import MyAppsPage from './components/MyAppsPage.jsx';
import Toast, { toast } from './components/Toast.jsx';

const TABS = [
  { key: 'apply', label: '发起报销' },
  { key: 'task',  label: '待办审批' },
  { key: 'my',    label: '我的申请' }
];

export default function App() {
  const [users, setUsers] = useState([]);
  const [currentId, setCurrentId] = useState(localStorage.getItem('uid') || 'zhangsan');
  const [tab, setTab] = useState('apply');

  useEffect(() => {
    api.listUsers()
      .then(setUsers)
      .catch(e => toast('加载用户失败: ' + e.message));
  }, []);

  useEffect(() => {
    localStorage.setItem('uid', currentId);
  }, [currentId]);

  const user = useMemo(
    () => users.find(u => u.userId === currentId),
    [users, currentId]
  );

  if (!user) {
    return <div className="card" style={{ margin: 30 }}>正在加载用户列表...</div>;
  }

  return (
    <>
      <header>
        <h1>报销审批工作流 Demo · Flowable + Spring Boot + React</h1>
        <LoginSwitcher
          users={users}
          currentId={currentId}
          currentUser={user}
          onChange={setCurrentId}
        />
      </header>
      <nav>
        {TABS.map(t => (
          <button
            key={t.key}
            className={tab === t.key ? 'active' : ''}
            onClick={() => setTab(t.key)}
          >
            {t.label}
          </button>
        ))}
      </nav>
      <main>
        {tab === 'apply' && <ApplyPage user={user} onSubmitted={() => setTab('my')} />}
        {tab === 'task'  && <TaskListPage user={user} />}
        {tab === 'my'    && <MyAppsPage user={user} />}
      </main>
      <Toast />
    </>
  );
}
