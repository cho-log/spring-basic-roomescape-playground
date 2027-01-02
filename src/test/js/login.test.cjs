const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const source = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/user-scripts.js'), 'utf8');

function page(response, email = 'admin@email.com', password = 'password') {
  const alerts = [];
  const requests = [];
  const elements = {
    email: { value: email },
    password: { value: password },
    'profile-name': { textContent: '' },
  };
  const context = {
    document: {
      addEventListener() {},
      getElementById(id) { return elements[id] || { addEventListener() {} }; },
      querySelector() { return { style: {}, parentElement: { style: {} } }; },
    },
    window: { location: { href: '/login' } },
    alert(message) { alerts.push(message); },
    console: { error() {}, log() {} },
    fetch(url, options) {
      requests.push({ url, options });
      return Promise.resolve(url === '/login' ? response : { ok: true, json: async () => ({ name: '어드민' }) });
    },
  };
  vm.createContext(context);
  vm.runInContext(source, context);
  return { context, alerts, requests };
}

test('로그인 실패를 알리고 로그인 화면을 유지한다', async () => {
  const { context, alerts, requests } = page({ ok: false, status: 401 });
  context.login();
  await new Promise(setImmediate);
  assert.deepEqual(alerts, ['Login failed']);
  assert.equal(context.window.location.href, '/login');
  assert.equal(requests.length, 1);
});

test('로그인 성공 후 메인 화면으로 이동한다', async () => {
  const { context, alerts, requests } = page({ ok: true, status: 200 });
  context.login();
  await new Promise(setImmediate);
  assert.equal(context.window.location.href, '/');
  assert.equal(alerts.length, 0);
  assert.deepEqual(requests.map(request => request.url), ['/login', '/login/check']);
});

test('필수 입력이 없으면 로그인 요청을 보내지 않는다', () => {
  const { context, alerts, requests } = page({ ok: true }, '', '');
  context.login();
  assert.equal(alerts.length, 1);
  assert.equal(requests.length, 0);
});
