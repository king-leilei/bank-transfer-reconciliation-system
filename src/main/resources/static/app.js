const $ = (selector) => document.querySelector(selector);
const today = new Date().toISOString().slice(0, 10);
$('#reconciliation-form [name="date"]').value = today;

function showToast(message, error = false) {
  const toast = $('#toast'); toast.textContent = message; toast.className = `toast show${error ? ' error' : ''}`;
  setTimeout(() => { toast.className = 'toast'; }, 3000);
}
function log(title, payload, error = false) {
  const line = document.createElement('p'); line.className = error ? 'error' : 'ok';
  line.textContent = `${new Date().toLocaleTimeString()}  ${title}  ${typeof payload === 'string' ? payload : JSON.stringify(payload)}`;
  const target = $('#activity-log'); if (target.querySelector('.muted')) target.innerHTML = ''; target.prepend(line);
}
async function request(path, options = {}) {
  const response = await fetch(path, options); const text = await response.text();
  let data; try { data = text ? JSON.parse(text) : {}; } catch { data = text; }
  if (!response.ok) throw new Error(data?.message || `请求失败：${response.status}`);
  return data;
}

$('#create-account-form').addEventListener('submit', async (event) => {
  event.preventDefault(); const data = Object.fromEntries(new FormData(event.target)); data.initialBalance = Number(data.initialBalance);
  try { const result = await request('/api/accounts', { method:'POST', headers:{'Content-Type':'application/json'}, body:JSON.stringify(data) }); showToast('账户创建成功'); log('创建账户成功', result); }
  catch (error) { showToast(error.message, true); log('创建账户失败', error.message, true); }
});

$('#query-account-form').addEventListener('submit', async (event) => {
  event.preventDefault(); const accountNo = new FormData(event.target).get('accountNo');
  try { const result = await request(`/api/accounts/${encodeURIComponent(accountNo)}`); $('#account-result').className = 'result'; $('#account-result').innerHTML = `<strong>${result.ownerName}</strong><br>账户号：${result.accountNo}<br>余额：<strong>¥ ${Number(result.balance).toFixed(2)}</strong>`; log('查询账户成功', result); }
  catch (error) { showToast(error.message, true); log('查询账户失败', error.message, true); }
});

$('#transfer-form').addEventListener('submit', async (event) => {
  event.preventDefault(); const form = Object.fromEntries(new FormData(event.target)); const key = form.idempotencyKey; delete form.idempotencyKey; form.amount = Number(form.amount);
  try { const result = await request('/api/transfers', { method:'POST', headers:{'Content-Type':'application/json','Idempotency-Key':key}, body:JSON.stringify(form) }); showToast('转账提交成功'); log('转账成功', result); }
  catch (error) { showToast(error.message, true); log('转账失败', error.message, true); }
});

$('#reconciliation-form').addEventListener('submit', async (event) => {
  event.preventDefault(); const date = new FormData(event.target).get('date');
  try { const result = await request(`/api/reconciliations/${date}`, { method:'POST' }); $('#reconciliation-result').className='result'; $('#reconciliation-result').innerHTML = `日期：<strong>${result.reconciliationDate}</strong><br>交易笔数：<strong>${result.transactionCount}</strong><br>交易金额：<strong>¥ ${Number(result.totalAmount).toFixed(2)}</strong><br>结果：<strong>${result.result}</strong>`; showToast('对账完成'); log('日终对账成功', result); }
  catch (error) { showToast(error.message, true); log('日终对账失败', error.message, true); }
});

fetch('/actuator/health').then((response) => {
  if (!response.ok) throw new Error('服务不可用');
  $('#service-status').className='service-badge online'; $('#service-status').innerHTML='<span></span>服务运行中';
}).catch(() => { $('#service-status').textContent='服务不可用'; });
