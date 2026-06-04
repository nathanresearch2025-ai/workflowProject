import { useEffect, useState } from 'react';

let pushFn = null;

export function toast(msg) {
  if (pushFn) pushFn(msg);
}

export default function Toast() {
  const [msg, setMsg] = useState('');
  const [show, setShow] = useState(false);

  useEffect(() => {
    pushFn = (m) => {
      setMsg(m);
      setShow(true);
      setTimeout(() => setShow(false), 2400);
    };
    return () => { pushFn = null; };
  }, []);

  return <div className={'toast' + (show ? ' show' : '')}>{msg}</div>;
}
