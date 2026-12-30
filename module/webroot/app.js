const MODES = {
  battery: ['Tiết kiệm pin', 'Giới hạn xung để máy mát hơn'],
  balance: ['Cân bằng', 'Giữ thiết lập gốc của máy'],
  performance: ['Hiệu năng', 'Phản hồi nhanh khi dùng nặng'],
  extreme: ['Tối đa', 'Tắt giảm xung do nhiệt, máy rất nóng'],
}

const run = command => ksu.exec(`sh /data/adb/modules/perfboost/perf.sh ${command}`).trim()
const list = document.getElementById('modes')
const panel = document.getElementById('panel')
const bubble = document.getElementById('bubble')
const net = document.getElementById('net')

function monitor() {
  document.getElementById('info').textContent = run('info').replace(/;/g, '\n')
}

function refresh() {
  const active = run('current')
  for (const button of list.children) button.classList.toggle('active', button.value === active)
  net.classList.toggle('active', run('netstate') === 'on')
  monitor()
}

for (const [mode, [name, detail]] of Object.entries(MODES)) {
  const button = document.createElement('button')
  button.value = mode
  button.innerHTML = `${name}<small>${detail}</small>`
  button.onclick = () => {
    ksu.toast(run(mode))
    refresh()
  }
  list.append(button)
}

net.onclick = () => {
  ksu.toast(run('net'))
  refresh()
}

bubble.onclick = () => {
  panel.hidden = !panel.hidden
  if (!panel.hidden) refresh()
}

setInterval(() => panel.hidden || monitor(), 3000)
