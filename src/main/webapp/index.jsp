<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>售后服务处理平台</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }
        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif; background: #f0f2f5; color: #333; }

        .header { background: linear-gradient(135deg, #1a73e8 0%, #0d47a1 100%); color: #fff; padding: 20px 40px; box-shadow: 0 2px 8px rgba(0,0,0,0.15); }
        .header h1 { font-size: 24px; font-weight: 600; }
        .header p { font-size: 13px; opacity: 0.85; margin-top: 4px; }

        .container { max-width: 1200px; margin: 30px auto; padding: 0 20px; }

        .stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px; margin-bottom: 30px; }
        .stat-card { background: #fff; border-radius: 10px; padding: 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); transition: transform 0.2s; }
        .stat-card:hover { transform: translateY(-2px); }
        .stat-card .label { font-size: 13px; color: #888; }
        .stat-card .value { font-size: 32px; font-weight: 600; margin-top: 6px; }
        .stat-card.pending { border-top: 3px solid #faad14; }
        .stat-card.processing { border-top: 3px solid #1890ff; }
        .stat-card.completed { border-top: 3px solid #52c41a; }
        .stat-card.closed { border-top: 3px solid #8c8c8c; }

        .tabs { display: flex; gap: 0; margin-bottom: 0; border-bottom: 2px solid #e8e8e8; }
        .tab { padding: 12px 24px; cursor: pointer; font-size: 14px; color: #666; border-bottom: 2px solid transparent; margin-bottom: -2px; transition: all 0.2s; background: none; border-top: none; border-left: none; border-right: none; }
        .tab.active { color: #1a73e8; border-bottom-color: #1a73e8; font-weight: 600; }
        .tab:hover { color: #1a73e8; }

        .panel { background: #fff; border-radius: 0 0 10px 10px; padding: 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }

        .toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
        .toolbar input { padding: 8px 14px; border: 1px solid #d9d9d9; border-radius: 6px; font-size: 14px; width: 280px; outline: none; }
        .toolbar input:focus { border-color: #1a73e8; box-shadow: 0 0 0 2px rgba(26,115,232,0.15); }
        .btn { padding: 8px 18px; border: none; border-radius: 6px; font-size: 14px; cursor: pointer; transition: all 0.2s; }
        .btn-primary { background: #1a73e8; color: #fff; }
        .btn-primary:hover { background: #1557b0; }
        .btn-danger { background: #ff4d4f; color: #fff; }
        .btn-danger:hover { background: #d9363e; }
        .btn-default { background: #f5f5f5; color: #666; }
        .btn-default:hover { background: #e8e8e8; }
        .btn-sm { padding: 4px 10px; font-size: 12px; }
        .btn + .btn { margin-left: 6px; }

        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 12px 14px; text-align: left; border-bottom: 1px solid #f0f0f0; }
        th { background: #fafafa; font-weight: 600; color: #555; }
        tr:hover td { background: #fafbfc; }

        .status { padding: 2px 10px; border-radius: 10px; font-size: 12px; display: inline-block; }
        .status-PENDING { background: #fff7e6; color: #fa8c16; }
        .status-ASSIGNED { background: #e6f7ff; color: #1890ff; }
        .status-PROCESSING { background: #e6f7ff; color: #096dd9; }
        .status-COMPLETED { background: #f6ffed; color: #389e0d; }
        .status-CLOSED { background: #f5f5f5; color: #8c8c8c; }
        .status-REJECTED { background: #fff1f0; color: #cf1322; }
        .status-CANCELLED { background: #fff1f0; color: #cf1322; }
        .status-IDLE { background: #f6ffed; color: #389e0d; }
        .status-BUSY { background: #fff7e6; color: #fa8c16; }
        .status-OFF { background: #f5f5f5; color: #8c8c8c; }

        .modal-mask { display: none; position: fixed; inset: 0; background: rgba(0,0,0,0.45); z-index: 100; align-items: center; justify-content: center; }
        .modal-mask.show { display: flex; }
        .modal { background: #fff; border-radius: 10px; padding: 28px; width: 480px; max-width: 90vw; box-shadow: 0 8px 32px rgba(0,0,0,0.2); }
        .modal h3 { margin-bottom: 20px; font-size: 18px; color: #333; }
        .form-group { margin-bottom: 14px; }
        .form-group label { display: block; font-size: 13px; color: #666; margin-bottom: 5px; }
        .form-group input, .form-group select, .form-group textarea { width: 100%; padding: 8px 12px; border: 1px solid #d9d9d9; border-radius: 6px; font-size: 14px; outline: none; font-family: inherit; }
        .form-group textarea { min-height: 80px; resize: vertical; }
        .form-group input:focus, .form-group select:focus, .form-group textarea:focus { border-color: #1a73e8; }
        .modal-footer { margin-top: 18px; text-align: right; }

        .hidden { display: none; }

        .empty { text-align: center; padding: 40px; color: #aaa; }
    </style>
</head>
<body>

<div class="header">
    <h1>🔧 售后服务处理平台</h1>
    <p>After-sales Service Management System</p>
</div>

<div class="container">
    <div class="stats" id="statsBar"></div>

    <div class="tabs">
        <button class="tab active" data-tab="request">服务请求</button>
        <button class="tab" data-tab="order">工单管理</button>
        <button class="tab" data-tab="customer">客户管理</button>
        <button class="tab" data-tab="product">产品管理</button>
        <button class="tab" data-tab="engineer">工程师管理</button>
        <button class="tab" data-tab="knowledge">知识库</button>
    </div>

    <div class="panel">
        <div class="toolbar">
            <input type="text" id="searchInput" placeholder="输入关键字搜索...">
            <button class="btn btn-primary" id="addBtn">+ 新增</button>
        </div>
        <div id="tableArea"></div>
    </div>
</div>

<div class="modal-mask" id="modal">
    <div class="modal">
        <h3 id="modalTitle">新增</h3>
        <div id="modalForm"></div>
        <div class="modal-footer">
            <button class="btn btn-default" onclick="closeModal()">取消</button>
            <button class="btn btn-primary" id="modalSave">保存</button>
        </div>
    </div>
</div>

<script>
const CTX = '<%= request.getContextPath() %>';

const tabConfigs = {
    request: { name: '服务请求', api: '/api/request', fields: [
        {key:'customerId', label:'客户ID', type:'number'},
        {key:'productId', label:'产品ID', type:'number'},
        {key:'serialNo', label:'产品序列号'},
        {key:'serviceType', label:'服务类型', type:'select', opts:['REPAIR','MAINTENANCE','INSTALL','COMPLAINT']},
        {key:'urgency', label:'紧急度', type:'select', opts:['LOW','MEDIUM','HIGH','URGENT']},
        {key:'contactName', label:'联系人'},
        {key:'contactPhone', label:'联系电话'},
        {key:'description', label:'问题描述', type:'textarea'}
    ]},
    order: { name: '工单', api: '/api/order', fields: [
        {key:'requestId', label:'服务请求ID', type:'number'},
        {key:'engineerId', label:'工程师ID', type:'number'},
        {key:'serviceType', label:'服务类型'},
        {key:'planVisitAt', label:'计划上门时间'},
        {key:'remark', label:'备注'}
    ]},
    customer: { name: '客户', api: '/api/customer', fields: [
        {key:'name', label:'客户名称'},
        {key:'contactName', label:'联系人'},
        {key:'phone', label:'电话'},
        {key:'email', label:'邮箱'},
        {key:'address', label:'地址'},
        {key:'level', label:'等级', type:'select', opts:['VIP','NORMAL','LOW']}
    ]},
    product: { name: '产品', api: '/api/product', fields: [
        {key:'name', label:'产品名称'},
        {key:'model', label:'型号'},
        {key:'category', label:'分类'},
        {key:'price', label:'价格', type:'number'},
        {key:'serialNo', label:'序列号'},
        {key:'customerId', label:'客户ID', type:'number'}
    ]},
    engineer: { name: '工程师', api: '/api/engineer', fields: [
        {key:'name', label:'姓名'},
        {key:'phone', label:'电话'},
        {key:'region', label:'负责区域'},
        {key:'skills', label:'技能标签(逗号分隔)'},
        {key:'status', label:'状态', type:'select', opts:['IDLE','BUSY','OFF']}
    ]},
    knowledge: { name: '知识库文章', api: '/api/knowledge', fields: [
        {key:'title', label:'标题'},
        {key:'type', label:'类型', type:'select', opts:['SOLUTION','CASE']},
        {key:'category', label:'分类'},
        {key:'tags', label:'标签'},
        {key:'content', label:'内容', type:'textarea'}
    ]}
};

let currentTab = 'request';
let editId = null;

async function api(method, url, body) {
    const opts = { method, headers: {'Content-Type': 'application/json'} };
    if (body) opts.body = JSON.stringify(body);
    const res = await fetch(CTX + url, opts);
    const data = await res.json();
    if (data.code !== 200) alert(data.message);
    return data;
}

function renderStatus(val) {
    if (!val) return '';
    return `<span class="status status-${val}">${val}</span>`;
}

async function loadStats() {
    const data = await api('GET', '/api/request?summary=true');
    const s = data.data || {};
    document.getElementById('statsBar').innerHTML = `
        <div class="stat-card pending"><div class="label">待处理 PENDING</div><div class="value">${s.PENDING || 0}</div></div>
        <div class="stat-card processing"><div class="label">处理中 PROCESSING</div><div class="value">${s.PROCESSING || 0}</div></div>
        <div class="stat-card completed"><div class="label">已完成 COMPLETED</div><div class="value">${s.COMPLETED || 0}</div></div>
        <div class="stat-card closed"><div class="label">已关闭 CLOSED</div><div class="value">${s.CLOSED || 0}</div></div>
    `;
}

async function loadTable() {
    const cfg = tabConfigs[currentTab];
    const keyword = document.getElementById('searchInput').value.trim();
    let url = cfg.api + '/';
    if (keyword) url += '?keyword=' + encodeURIComponent(keyword);

    const data = await api('GET', url);
    const list = data.data || [];

    if (list.length === 0) {
        document.getElementById('tableArea').innerHTML = '<div class="empty">暂无数据</div>';
        return;
    }

    const cols = Object.keys(list[0]).filter(k => k !== 'id' && k !== 'createdAt' && k !== 'updatedAt').concat(['createdAt']);

    let html = '<table><thead><tr><th>ID</th>' + cols.map(c => `<th>${labelize(c)}</th>`).join('') + '<th>操作</th></tr></thead><tbody>';
    for (const row of list) {
        html += `<tr><td>${row.id}</td>`;
        for (const c of cols) {
            let v = row[c] == null ? '' : row[c];
            if (c === 'status') v = renderStatus(v);
            html += `<td>${v}</td>`;
        }
        html += `<td>
            <button class="btn btn-default btn-sm" onclick="editRow(${row.id})">编辑</button>
            <button class="btn btn-danger btn-sm" onclick="delRow(${row.id})">删除</button>
        </td></tr>`;
    }
    html += '</tbody></table>';
    document.getElementById('tableArea').innerHTML = html;
}

function labelize(s) {
    const map = {
        requestNo:'请求单号', orderNo:'工单号', customerId:'客户ID', productId:'产品ID',
        engineerId:'工程师ID', serviceType:'服务类型', contactName:'联系人', contactPhone:'联系电话',
        serialNo:'序列号', urgency:'紧急度', status:'状态', region:'区域', skills:'技能',
        category:'分类', title:'标题', type:'类型', content:'内容', tags:'标签',
        favoriteCount:'收藏数', price:'价格', model:'型号', workload:'工作量',
        level:'等级', email:'邮箱', address:'地址', name:'名称/姓名', phone:'电话',
        description:'描述', planVisitAt:'计划上门时间', startedAt:'开始时间', completedAt:'完成时间',
        totalCost:'总费用', solution:'解决方案', remark:'备注', createdAt:'创建时间', updatedAt:'更新时间',
        authorId:'作者ID', requestId:'请求ID'
    };
    return map[s] || s;
}

function buildForm(fields, data) {
    return fields.map(f => {
        let val = data ? data[f.key] : '';
        let input;
        if (f.type === 'textarea') {
            input = `<textarea id="f_${f.key}">${val || ''}</textarea>`;
        } else if (f.type === 'select') {
            input = `<select id="f_${f.key}">${f.opts.map(o => `<option ${val===o?'selected':''}>${o}</option>`).join('')}</select>`;
        } else {
            input = `<input type="${f.type || 'text'}" id="f_${f.key}" value="${val || ''}">`;
        }
        return `<div class="form-group"><label>${f.label}</label>${input}</div>`;
    }).join('');
}

function collectForm(fields) {
    const obj = {};
    for (const f of fields) {
        const el = document.getElementById('f_' + f.key);
        let v = el.value;
        if (f.type === 'number') v = v === '' ? null : Number(v);
        obj[f.key] = v;
    }
    return obj;
}

function openModal(data) {
    const cfg = tabConfigs[currentTab];
    editId = data ? data.id : null;
    document.getElementById('modalTitle').textContent = data ? `编辑${cfg.name}` : `新增${cfg.name}`;
    document.getElementById('modalForm').innerHTML = buildForm(cfg.fields, data);
    document.getElementById('modal').classList.add('show');
}

function closeModal() {
    document.getElementById('modal').classList.remove('show');
    editId = null;
}

async function saveModal() {
    const cfg = tabConfigs[currentTab];
    const body = collectForm(cfg.fields);
    let url, method;
    if (editId) {
        url = `${cfg.api}/update/${editId}`;
        method = 'POST';
    } else {
        url = cfg.api + '/';
        method = 'POST';
    }
    const res = await api(method, url, body);
    if (res.code === 200) {
        closeModal();
        loadTable();
        loadStats();
    }
}

async function editRow(id) {
    const cfg = tabConfigs[currentTab];
    const res = await api('GET', `${cfg.api}/${id}`);
    if (res.code === 200) openModal(res.data);
}

async function delRow(id) {
    if (!confirm('确定删除吗？')) return;
    const cfg = tabConfigs[currentTab];
    const res = await api('POST', `${cfg.api}/delete/${id}`);
    if (res.code === 200) { loadTable(); loadStats(); }
}

document.querySelectorAll('.tab').forEach(t => {
    t.addEventListener('click', () => {
        document.querySelectorAll('.tab').forEach(x => x.classList.remove('active'));
        t.classList.add('active');
        currentTab = t.dataset.tab;
        document.getElementById('searchInput').value = '';
        loadTable();
    });
});

document.getElementById('addBtn').addEventListener('click', () => openModal(null));
document.getElementById('modalSave').addEventListener('click', saveModal);
document.getElementById('searchInput').addEventListener('input', () => loadTable());

loadStats();
loadTable();
</script>

</body>
</html>