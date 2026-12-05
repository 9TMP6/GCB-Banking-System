(() => {
  document.addEventListener('DOMContentLoaded', async () => {
    const {
      apiFetch,
      ensureSession,
      escapeHtml,
      formatCardNumber,
      formatDateTime,
      formatVND,
      logout,
      showToast,
    } = window.GCB;

    const session = await ensureSession({ redirectOnFail: true });
    if (!session || !session.numberAccount) {
      return;
    }
    if (session.role !== 'ADMIN') {
      showToast('Tài khoản không có quyền ROLE_ADMIN.', 'error');
      setTimeout(() => {
        window.location.href = 'dashboard.html';
      }, 500);
      return;
    }

    let accounts = [];
    let cards = [];
    let transactions = [];
    let spendings = [];
    let activeSpendCard = '';

    document.getElementById('admin-account-number').textContent = session.numberAccount;

    const yesterday = new Date(Date.now() - 86400000).toISOString().split('T')[0];
    document.getElementById('ad-c-dob').max = yesterday;
    document.getElementById('ad-e-dob').max = yesterday;

    function openModal(id) {
      document.getElementById(id)?.classList.remove('hidden');
    }

    function closeModal(id) {
      document.getElementById(id)?.classList.add('hidden');
    }

    function switchTab(tabName) {
      document.querySelectorAll('.admin-nav-tab').forEach((btn) => {
        const active = btn.dataset.adminTab === tabName;
        btn.classList.toggle('bg-[#1558C9]', active);
        btn.classList.toggle('text-white', active);
        btn.classList.toggle('text-slate-400', !active);
      });
      document.querySelectorAll('.admin-panel').forEach((panel) => {
        panel.classList.toggle('hidden', panel.id !== `panel-${tabName}`);
      });
    }

    function renderStats() {
      const activeAccs = accounts.filter((a) => !a.deleteAt);
      const activeCards = cards.filter((c) => !c.deleteAt);
      document.getElementById('stat-total-accounts').textContent = String(activeAccs.length);
      document.getElementById('stat-blocked-accounts').textContent = String(activeAccs.filter((a) => a.blocked).length);
      document.getElementById('stat-auth-accounts').textContent = String(activeAccs.filter((a) => a.authenticated).length);
      document.getElementById('stat-total-cards').textContent = String(activeCards.length);
      document.getElementById('stat-total-tx').textContent = String(transactions.length);
    }

    function populateRelationSelects() {
      const activeAccs = accounts.filter((a) => !a.deleteAt);
      const activeCards = cards.filter((c) => !c.deleteAt);
      const creditCards = activeCards.filter((c) => c.typeCard === 'CREDIT');

      const txAccSel = document.getElementById('ad-tx-acc');
      txAccSel.innerHTML = activeAccs.length
        ? activeAccs
            .map((a) => `<option value="${escapeHtml(a.id)}">${escapeHtml(a.numberAccount)} — ${escapeHtml(a.nameOwner)}</option>`)
            .join('')
        : '<option value="">-- Chưa có tài khoản --</option>';

      const txCardSel = document.getElementById('ad-tx-card');
      txCardSel.innerHTML = activeCards.length
        ? activeCards
            .map(
              (c) =>
                `<option value="${escapeHtml(c.id)}" data-type="${escapeHtml(c.typeCard)}" data-num="${escapeHtml(c.numberCard)}">${escapeHtml(c.numberCard)} (${escapeHtml(c.typeCard)} • ${escapeHtml(c.nameOwner || '')})</option>`
            )
            .join('')
        : '<option value="">-- Chưa có thẻ --</option>';

      const creditOptions = creditCards.length
        ? creditCards
            .map(
              (c) =>
                `<option value="${escapeHtml(c.numberCard)}" data-id="${escapeHtml(c.id)}">${escapeHtml(c.numberCard)} — ${escapeHtml(c.nameOwner || '')}</option>`
            )
            .join('')
        : '';

      document.getElementById('spend-card-select').innerHTML =
        `<option value="">-- Chọn thẻ CREDIT (${creditCards.length}) --</option>` + creditOptions;

      document.getElementById('ad-sp-card').innerHTML = creditCards.length
        ? creditCards
            .map((c) => `<option value="${escapeHtml(c.id)}" data-num="${escapeHtml(c.numberCard)}">${escapeHtml(c.numberCard)} — ${escapeHtml(c.nameOwner || '')}</option>`)
            .join('')
        : '<option value="">-- Chưa có thẻ CREDIT --</option>';
    }

    // =========================================================
    // 1. ACCOUNTS RENDER & ACTIONS (/accounts/ad/**)
    // =========================================================
    function renderAccounts() {
      const tbody = document.getElementById('admin-accounts-body');
      const q = document.getElementById('admin-account-search').value.trim().toLowerCase();
      const showDeleted = document.getElementById('chk-show-deleted-acc').checked;

      const list = accounts.filter((a) => {
        if (!showDeleted && a.deleteAt) return false;
        if (!q) return true;
        return [a.numberAccount, a.nameOwner, a.email, a.numberPhone, a.role, a.defaultCard]
          .filter(Boolean)
          .some((v) => String(v).toLowerCase().includes(q));
      });

      if (!list.length) {
        tbody.innerHTML = `<tr><td colspan="5" class="py-8 text-center text-slate-400 text-sm">Không tìm thấy tài khoản phù hợp.</td></tr>`;
        return;
      }

      tbody.innerHTML = list
        .map((acc) => {
          const isDeleted = Boolean(acc.deleteAt);
          const roleBadge =
            acc.role === 'ADMIN'
              ? '<span class="px-2 py-0.5 rounded-full badge-accent text-[10px]">ADMIN</span>'
              : '<span class="px-2 py-0.5 rounded-full badge-secondary text-[10px] font-semibold">USER</span>';

          const blockBadge = isDeleted
            ? '<span class="px-2 py-0.5 rounded-full bg-slate-800 border border-slate-600 text-slate-400 text-[10px]">Đã xóa</span>'
            : acc.blocked
            ? '<span class="px-2 py-0.5 rounded-full bg-rose-500/20 border border-rose-400/40 text-rose-300 text-[10px] font-semibold">Đã khóa</span>'
            : '<span class="px-2 py-0.5 rounded-full bg-[#1558C9]/25 border border-[#1558C9]/60 text-blue-200 text-[10px] font-semibold">Hoạt động</span>';

          const authBadge = acc.authenticated
            ? '<span class="px-2 py-0.5 rounded-full bg-[#D4FF24]/15 border border-[#D4FF24]/50 text-[#D4FF24] text-[10px] font-semibold">Đã xác thực</span>'
            : '<span class="px-2 py-0.5 rounded-full bg-slate-800 border border-slate-700 text-slate-400 text-[10px]">Chưa XT</span>';

          const actionsHtml = isDeleted
            ? '<span class="text-xs text-slate-500 italic">Đã xóa mềm</span>'
            : `
              <div class="inline-flex flex-wrap justify-end gap-1.5">
                <button type="button" data-acc-act="block" data-acc="${escapeHtml(acc.numberAccount)}" class="${
                acc.blocked ? 'btn-gcb-accent' : 'btn-gcb-ghost'
              } px-2.5 py-1 text-[11px]">${acc.blocked ? 'Mở khóa' : 'Khóa'}</button>
                <button type="button" data-acc-act="auth" data-acc="${escapeHtml(acc.numberAccount)}" class="btn-gcb-ghost px-2.5 py-1 text-[11px]">${
                acc.authenticated ? 'Hủy XT' : 'Xác thực'
              }</button>
                <button type="button" data-acc-act="edit" data-acc="${escapeHtml(acc.numberAccount)}" class="btn-gcb-secondary px-2.5 py-1 text-[11px]">Sửa</button>
                <button type="button" data-acc-act="ops" data-acc="${escapeHtml(acc.numberAccount)}" class="btn-gcb-ghost px-2.5 py-1 text-[11px]">MK/Role/Thẻ</button>
                <button type="button" data-acc-act="issue-card" data-acc="${escapeHtml(acc.numberAccount)}" class="btn-gcb-ghost px-2.5 py-1 text-[11px]">+Thẻ</button>
                <button type="button" data-acc-act="delete" data-acc="${escapeHtml(acc.numberAccount)}" class="cursor-pointer px-2.5 py-1 rounded-lg bg-rose-500/15 hover:bg-rose-500/30 border border-rose-500/35 text-rose-300 text-[11px] font-semibold">Xóa</button>
              </div>`;

          return `
            <tr class="hover:bg-[#1558C9]/10 transition-colors ${isDeleted ? 'opacity-55' : ''}">
              <td class="py-3 pr-3 whitespace-nowrap">
                <div class="font-mono-num tabular-nums text-xs font-bold text-white">${escapeHtml(acc.numberAccount)}</div>
                <div class="text-[11px] text-slate-400 font-mono-num tabular-nums">Mặc định: ${escapeHtml(acc.defaultCard || 'Chưa gán')}</div>
              </td>
              <td class="py-3 px-3">
                <div class="text-sm font-medium text-white">${escapeHtml(acc.nameOwner)}</div>
                <div class="text-[11px] text-slate-400 tabular-nums">${escapeHtml(acc.gender || '')} • ${escapeHtml(acc.birthday || '')}</div>
              </td>
              <td class="py-3 px-3 text-xs text-slate-300">
                <div>${escapeHtml(acc.email)}</div>
                <div class="text-slate-400 font-mono-num tabular-nums">${escapeHtml(acc.numberPhone)}</div>
              </td>
              <td class="py-3 px-3">
                <div class="flex flex-wrap gap-1">${roleBadge}${blockBadge}${authBadge}</div>
              </td>
              <td class="py-3 pl-3 text-right">${actionsHtml}</td>
            </tr>`;
        })
        .join('');

      tbody.querySelectorAll('[data-acc-act]').forEach((btn) => {
        btn.addEventListener('click', () => onAccountRowAction(btn.dataset.acc, btn.dataset.accAct));
      });
    }

    async function onAccountRowAction(numberAccount, act) {
      const acc = accounts.find((a) => a.numberAccount === numberAccount);
      if (!acc) return;

      if (act === 'block' || act === 'auth') {
        const path = act === 'block' ? 'block' : 'authenticate';
        try {
          const res = await apiFetch(`/accounts/ad/${encodeURIComponent(numberAccount)}/${path}`, { method: 'PATCH' });
          showToast(res.message || 'Đã cập nhật trạng thái tài khoản!', 'success');
          await loadAccountsAndCards();
        } catch (err) {
          showToast(err.message, 'error');
        }
        return;
      }

      if (act === 'edit') {
        document.getElementById('ad-e-acc').value = acc.numberAccount;
        document.getElementById('ad-e-acc-label').textContent = acc.numberAccount;
        document.getElementById('ad-e-name').value = acc.nameOwner || '';
        document.getElementById('ad-e-role').value = acc.role || 'USER';
        document.getElementById('ad-e-dob').value = acc.birthday || '';
        document.getElementById('ad-e-gender').value = acc.gender || 'MALE';
        document.getElementById('ad-e-email').value = acc.email || '';
        document.getElementById('ad-e-phone').value = acc.numberPhone || '';
        document.getElementById('ad-e-auth').checked = Boolean(acc.authenticated);
        document.getElementById('ad-e-blocked').checked = Boolean(acc.blocked);
        openModal('modal-acc-edit');
        return;
      }

      if (act === 'ops') {
        document.getElementById('ad-ops-acc').value = acc.numberAccount;
        document.getElementById('ad-ops-acc-label').textContent = acc.numberAccount;
        document.getElementById('ad-ops-role').value = acc.role || 'USER';
        document.getElementById('ad-ops-defcard').value = acc.defaultCard || '';
        document.getElementById('ad-ops-newpass').value = '';
        openModal('modal-acc-ops');
        return;
      }

      if (act === 'issue-card') {
        document.getElementById('ad-cc-account').value = acc.numberAccount;
        openModal('modal-card-create');
        return;
      }

      if (act === 'delete') {
        if (!window.confirm(`Xác nhận xóa mềm tài khoản ${numberAccount} và toàn bộ thẻ liên kết?`)) return;
        try {
          const res = await apiFetch(`/accounts/ad/${encodeURIComponent(numberAccount)}`, { method: 'DELETE' });
          showToast(res.message || 'Đã xóa tài khoản!', 'success');
          await loadAccountsAndCards();
        } catch (err) {
          showToast(err.message, 'error');
        }
      }
    }

    // =========================================================
    // 2. CARDS RENDER & ACTIONS (/cards/ad/**)
    // =========================================================
    function renderCards() {
      const tbody = document.getElementById('admin-cards-body');
      const q = document.getElementById('admin-card-search').value.trim().toLowerCase();
      const showDeleted = document.getElementById('chk-show-deleted-card').checked;

      const list = cards.filter((c) => {
        if (!showDeleted && c.deleteAt) return false;
        if (!q) return true;
        return [c.numberCard, c.nameOwner, c.typeCard, c.gradeCard]
          .filter(Boolean)
          .some((v) => String(v).toLowerCase().includes(q));
      });

      if (!list.length) {
        tbody.innerHTML = `<tr><td colspan="6" class="py-8 text-center text-slate-400 text-sm">Không tìm thấy thẻ phù hợp.</td></tr>`;
        return;
      }

      tbody.innerHTML = list
        .map((card) => {
          const isDeleted = Boolean(card.deleteAt);
          const statusBadge = isDeleted
            ? '<span class="px-2 py-0.5 rounded-full bg-slate-800 border border-slate-600 text-slate-400 text-[10px]">Đã xóa</span>'
            : card.blocked
            ? '<span class="px-2 py-0.5 rounded-full bg-rose-500/20 border border-rose-400/40 text-rose-300 text-[10px] font-semibold">Đang khóa</span>'
            : '<span class="px-2 py-0.5 rounded-full bg-[#D4FF24]/15 border border-[#D4FF24]/50 text-[#D4FF24] text-[10px] font-semibold">Hoạt động</span>';

          const spendBtn =
            card.typeCard === 'CREDIT'
              ? `<button type="button" data-card-act="spendings" data-card="${escapeHtml(card.numberCard)}" class="btn-gcb-ghost px-2.5 py-1 text-[11px]">Chi tiêu</button>`
              : '';

          const actionsHtml = isDeleted
            ? '<span class="text-xs text-slate-500 italic">Đã xóa mềm</span>'
            : `
              <div class="inline-flex flex-wrap justify-end gap-1.5">
                <button type="button" data-card-act="block" data-card="${escapeHtml(card.numberCard)}" class="${
                card.blocked ? 'btn-gcb-accent' : 'btn-gcb-ghost'
              } px-2.5 py-1 text-[11px]">${card.blocked ? 'Mở khóa' : 'Khóa'}</button>
                <button type="button" data-card-act="upgrade" data-card="${escapeHtml(card.numberCard)}" class="btn-gcb-secondary px-2.5 py-1 text-[11px]">Nâng hạng</button>
                <button type="button" data-card-act="edit" data-card="${escapeHtml(card.numberCard)}" class="btn-gcb-ghost px-2.5 py-1 text-[11px]">Sửa/PIN</button>
                ${spendBtn}
                <button type="button" data-card-act="delete" data-card="${escapeHtml(card.numberCard)}" class="cursor-pointer px-2.5 py-1 rounded-lg bg-rose-500/15 hover:bg-rose-500/30 border border-rose-500/35 text-rose-300 text-[11px] font-semibold">Xóa</button>
              </div>`;

          return `
            <tr class="hover:bg-[#1558C9]/10 transition-colors ${isDeleted ? 'opacity-55' : ''}">
              <td class="py-3 pr-3 font-mono-num tabular-nums text-xs font-bold text-white whitespace-nowrap">${escapeHtml(formatCardNumber(card.numberCard))}</td>
              <td class="py-3 px-3">
                <div class="text-sm font-medium text-white">${escapeHtml(card.nameOwner || '—')}</div>
                <div class="text-[11px]">
                  <span class="text-blue-300 font-semibold">${escapeHtml(card.typeCard)}</span>
                  <span class="text-slate-500 mx-1">•</span>
                  <span class="text-[#D4FF24] font-semibold">${escapeHtml(card.gradeCard)}</span>
                  <span class="text-slate-400 ml-1">(${escapeHtml(card.effectivenessTime)}Y)</span>
                </div>
              </td>
              <td class="py-3 px-3 text-right font-mono-num tabular-nums text-xs font-bold text-[#D4FF24] whitespace-nowrap">${escapeHtml(formatVND(card.balance))}</td>
              <td class="py-3 px-3 text-right font-mono-num tabular-nums text-[11px] text-slate-300 whitespace-nowrap">
                <div>${escapeHtml(formatVND(card.minLimitTrans))} – ${escapeHtml(formatVND(card.maxLimitTrans))}</div>
                <div class="text-slate-400">Phí: ${escapeHtml(formatVND(card.feeTrans))}</div>
              </td>
              <td class="py-3 px-3 whitespace-nowrap">${statusBadge}</td>
              <td class="py-3 pl-3 text-right">${actionsHtml}</td>
            </tr>`;
        })
        .join('');

      tbody.querySelectorAll('[data-card-act]').forEach((btn) => {
        btn.addEventListener('click', () => onCardRowAction(btn.dataset.card, btn.dataset.cardAct));
      });
    }

    async function onCardRowAction(numberCard, act) {
      const card = cards.find((c) => c.numberCard === numberCard);
      if (!card) return;

      if (act === 'block' || act === 'upgrade') {
        try {
          const res = await apiFetch(`/cards/ad/${encodeURIComponent(numberCard)}/${act}`, { method: 'PATCH' });
          showToast(res.message || 'Cập nhật thẻ thành công!', 'success');
          await loadAccountsAndCards();
        } catch (err) {
          showToast(err.message, 'error');
        }
        return;
      }

      if (act === 'edit') {
        document.getElementById('ad-ce-number').value = card.numberCard;
        document.getElementById('ad-ce-label').textContent = formatCardNumber(card.numberCard);
        document.getElementById('ad-ce-grade').value = card.gradeCard || 'BASIC';
        document.getElementById('ad-ce-eff').value = card.effectivenessTime || 5;
        document.getElementById('ad-ce-min').value = card.minLimitTrans ?? 50000;
        document.getElementById('ad-ce-max').value = card.maxLimitTrans ?? 3000000;
        document.getElementById('ad-ce-fee').value = card.feeTrans ?? 3000;
        document.getElementById('ad-ce-blocked').checked = Boolean(card.blocked);
        document.getElementById('ad-ce-pin').value = '';
        openModal('modal-card-edit');
        return;
      }

      if (act === 'spendings') {
        switchTab('spendings');
        document.getElementById('spend-card-input').value = card.numberCard;
        document.getElementById('spend-card-select').value = card.numberCard;
        await loadSpendingsByCard(card.numberCard);
        return;
      }

      if (act === 'delete') {
        if (!window.confirm(`Xác nhận xóa mềm thẻ ${numberCard}?`)) return;
        try {
          const res = await apiFetch(`/cards/ad/${encodeURIComponent(numberCard)}`, { method: 'DELETE' });
          showToast(res.message || 'Đã xóa thẻ!', 'success');
          await loadAccountsAndCards();
        } catch (err) {
          showToast(err.message, 'error');
        }
      }
    }

    // =========================================================
    // 3. TRANSACTIONS RENDER & ACTIONS (/transactions/ad/**)
    // =========================================================
    function renderTransactions() {
      const tbody = document.getElementById('admin-tx-body');
      document.getElementById('stat-total-tx').textContent = String(transactions.length);

      if (!transactions.length) {
        tbody.innerHTML = `<tr><td colspan="6" class="py-8 text-center text-slate-400 text-sm">Không có bản ghi giao dịch nào.</td></tr>`;
        return;
      }

      tbody.innerHTML = transactions
        .map(
          (t) => `
          <tr class="hover:bg-[#1558C9]/10 transition-colors">
            <td class="py-3 pr-3 font-mono-num text-[11px] text-slate-400 max-w-[110px] truncate" title="${escapeHtml(t.id)}">${escapeHtml(t.id || '—')}</td>
            <td class="py-3 px-3 text-xs text-slate-300 font-mono-num tabular-nums whitespace-nowrap">${escapeHtml(formatDateTime(t.time))}</td>
            <td class="py-3 px-3 text-xs font-mono-num tabular-nums text-white whitespace-nowrap">
              <span>${escapeHtml(t.source)}</span>
              <span class="text-[#D4FF24] mx-1 font-bold">&rarr;</span>
              <span>${escapeHtml(t.target)}</span>
            </td>
            <td class="py-3 px-3 text-xs font-mono-num tabular-nums text-blue-300 whitespace-nowrap">${escapeHtml(t.numberCard || '—')}</td>
            <td class="py-3 px-3 text-right font-mono-num tabular-nums text-xs font-bold text-[#D4FF24] whitespace-nowrap">${escapeHtml(formatVND(t.amount))}</td>
            <td class="py-3 pl-3 text-xs text-slate-300 max-w-[220px] truncate" title="${escapeHtml(t.content)}">${escapeHtml(t.content || '—')}</td>
          </tr>`
        )
        .join('');
    }

    async function loadAllTransactions() {
      const res = await apiFetch('/transactions/ad');
      transactions = Array.isArray(res?.data) ? res.data : [];
      renderTransactions();
    }

    // =========================================================
    // 4. SPENDINGS RENDER & ACTIONS (/spendings/ad/**)
    // =========================================================
    function renderSpendings() {
      const tbody = document.getElementById('admin-spendings-body');
      if (!spendings.length) {
        tbody.innerHTML = `<tr><td colspan="5" class="py-8 text-center text-slate-400 text-sm">Không có khoản chi tiêu nào cho truy vấn hiện tại.</td></tr>`;
        return;
      }

      tbody.innerHTML = spendings
        .map((s) => {
          const isDeleted = Boolean(s.deleteAt);
          const status = isDeleted
            ? '<span class="px-2 py-0.5 rounded-full bg-slate-800 border border-slate-600 text-slate-400 text-[10px]">Đã xóa</span>'
            : '<span class="px-2 py-0.5 rounded-full bg-[#D4FF24]/15 border border-[#D4FF24]/50 text-[#D4FF24] text-[10px] font-semibold">Hiệu lực</span>';

          const delBtn =
            !isDeleted && s.id
              ? `<button type="button" data-del-spend="${escapeHtml(s.id)}" class="cursor-pointer px-3 py-1 rounded-lg bg-rose-500/15 hover:bg-rose-500/30 border border-rose-500/35 text-rose-300 text-xs font-semibold">Xóa</button>`
              : '<span class="text-xs text-slate-500">—</span>';

          return `
            <tr class="hover:bg-[#1558C9]/10 transition-colors ${isDeleted ? 'opacity-55' : ''}">
              <td class="py-3 pr-3 font-mono-num text-[11px] text-slate-400 max-w-[140px] truncate" title="${escapeHtml(s.id || '')}">${escapeHtml(s.id || '—')}</td>
              <td class="py-3 px-3 text-xs font-mono-num tabular-nums">
                <div class="text-white">${escapeHtml(formatDateTime(s.dateSpending))}</div>
                <div class="text-[11px] text-slate-500">${escapeHtml(s.dateSpending || '')}</div>
              </td>
              <td class="py-3 px-3 text-right font-mono-num tabular-nums text-xs font-bold text-[#D4FF24] whitespace-nowrap">${escapeHtml(formatVND(s.amount))}</td>
              <td class="py-3 px-3 whitespace-nowrap">${status}</td>
              <td class="py-3 pl-3 text-right whitespace-nowrap">${delBtn}</td>
            </tr>`;
        })
        .join('');

      tbody.querySelectorAll('[data-del-spend]').forEach((btn) => {
        btn.addEventListener('click', async () => {
          const id = btn.dataset.delSpend;
          if (!window.confirm(`Xóa khoản chi tiêu ${id}?`)) return;
          try {
            const res = await apiFetch(`/spendings/ad/${encodeURIComponent(id)}`, { method: 'DELETE' });
            showToast(res.message || 'Đã xóa khoản chi tiêu!', 'success');
            if (activeSpendCard) await loadSpendingsByCard(activeSpendCard);
          } catch (err) {
            showToast(err.message, 'error');
          }
        });
      });
    }

    async function loadSpendingsByCard(numberCard) {
      if (!numberCard) return showToast('Vui lòng chọn hoặc nhập số thẻ CREDIT.', 'error');
      activeSpendCard = numberCard;
      try {
        const res = await apiFetch(`/spendings/ad?numberCard=${encodeURIComponent(numberCard)}`);
        spendings = Array.isArray(res?.data) ? res.data : [];
        renderSpendings();
      } catch (err) {
        showToast(err.message, 'error');
      }
    }

    // =========================================================
    // MASTER LOAD & FORM BINDINGS
    // =========================================================
    async function loadAccountsAndCards() {
      const [accRes, cardRes] = await Promise.all([apiFetch('/accounts/ad'), apiFetch('/cards/ad')]);
      accounts = Array.isArray(accRes?.data) ? accRes.data : [];
      cards = Array.isArray(cardRes?.data) ? cardRes.data : [];
      populateRelationSelects();
      renderStats();
      renderAccounts();
      renderCards();
    }

    async function loadAllAdminData() {
      try {
        const [accRes, cardRes, txRes] = await Promise.all([
          apiFetch('/accounts/ad'),
          apiFetch('/cards/ad'),
          apiFetch('/transactions/ad'),
        ]);
        accounts = Array.isArray(accRes?.data) ? accRes.data : [];
        cards = Array.isArray(cardRes?.data) ? cardRes.data : [];
        transactions = Array.isArray(txRes?.data) ? txRes.data : [];
        populateRelationSelects();
        renderStats();
        renderAccounts();
        renderCards();
        renderTransactions();
      } catch (err) {
        showToast(err.message || 'Không thể tải dữ liệu quản trị.', 'error');
      }
    }

    // Tab switching
    document.querySelectorAll('.admin-nav-tab').forEach((btn) => {
      btn.addEventListener('click', () => switchTab(btn.dataset.adminTab));
    });

    // Global modal close handlers
    document.querySelectorAll('[data-close-modal]').forEach((btn) => {
      btn.addEventListener('click', () => closeModal(btn.dataset.closeModal));
    });
    document.querySelectorAll('[data-modal-backdrop]').forEach((backdrop) => {
      backdrop.addEventListener('click', (e) => {
        if (e.target === backdrop) backdrop.classList.add('hidden');
      });
    });
    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape') {
        document.querySelectorAll('[data-modal-backdrop]').forEach((m) => m.classList.add('hidden'));
      }
    });

    // Header buttons
    document.getElementById('btn-admin-logout').addEventListener('click', logout);
    document.getElementById('btn-admin-refresh').addEventListener('click', () => {
      loadAllAdminData();
      showToast('Đang đồng bộ toàn bộ dữ liệu quản trị GCB...', 'info');
    });

    // --- Account Panel Events ---
    document.getElementById('btn-open-acc-create').addEventListener('click', () => openModal('modal-acc-create'));
    document.getElementById('admin-account-search').addEventListener('input', renderAccounts);
    document.getElementById('chk-show-deleted-acc').addEventListener('change', renderAccounts);

    // GET /accounts/ad/{numberAccount}
    document.getElementById('acc-lookup-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const stk = document.getElementById('admin-account-search').value.trim();
      if (!stk) return showToast('Nhập số tài khoản cần tra cứu API.', 'error');
      try {
        const res = await apiFetch(`/accounts/ad/${encodeURIComponent(stk)}`);
        accounts = Array.isArray(res?.data) ? res.data : [];
        document.getElementById('admin-account-search').value = '';
        renderAccounts();
        showToast(`Tìm thấy ${accounts.length} bản ghi cho STK ${stk}.`, 'success');
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    document.getElementById('btn-acc-reset-list').addEventListener('click', async () => {
      document.getElementById('admin-account-search').value = '';
      await loadAccountsAndCards();
    });

    // POST /accounts/ad/register
    document.getElementById('form-acc-create').addEventListener('submit', async (e) => {
      e.preventDefault();
      const payload = {
        numberAccount: document.getElementById('ad-c-acc').value.trim(),
        role: document.getElementById('ad-c-role').value,
        passwordAccount: document.getElementById('ad-c-pass').value,
        nameOwner: document.getElementById('ad-c-name').value.trim(),
        birthday: document.getElementById('ad-c-dob').value,
        gender: document.getElementById('ad-c-gender').value,
        email: document.getElementById('ad-c-email').value.trim(),
        numberPhone: document.getElementById('ad-c-phone').value.trim(),
        authenticated: document.getElementById('ad-c-auth').checked,
        blocked: document.getElementById('ad-c-blocked').checked,
      };
      try {
        const res = await apiFetch('/accounts/ad/register', { method: 'POST', body: JSON.stringify(payload) });
        showToast(res.message || 'Tạo tài khoản thành công!', 'success');
        e.target.reset();
        document.getElementById('ad-c-auth').checked = true;
        closeModal('modal-acc-create');
        await loadAccountsAndCards();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // PUT /accounts/ad/{numberAccount}
    document.getElementById('form-acc-edit').addEventListener('submit', async (e) => {
      e.preventDefault();
      const stk = document.getElementById('ad-e-acc').value;
      const payload = {
        nameOwner: document.getElementById('ad-e-name').value.trim(),
        birthday: document.getElementById('ad-e-dob').value,
        gender: document.getElementById('ad-e-gender').value,
        email: document.getElementById('ad-e-email').value.trim(),
        numberPhone: document.getElementById('ad-e-phone').value.trim(),
        role: document.getElementById('ad-e-role').value,
        authenticated: document.getElementById('ad-e-auth').checked,
        blocked: document.getElementById('ad-e-blocked').checked,
      };
      try {
        const res = await apiFetch(`/accounts/ad/${encodeURIComponent(stk)}`, {
          method: 'PUT',
          body: JSON.stringify(payload),
        });
        showToast(res.message || 'Cập nhật tài khoản thành công!', 'success');
        closeModal('modal-acc-edit');
        await loadAccountsAndCards();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // PATCH /accounts/ad/{numberAccount}/reset-password
    document.getElementById('form-acc-reset-pass').addEventListener('submit', async (e) => {
      e.preventDefault();
      const stk = document.getElementById('ad-ops-acc').value;
      const newPass = document.getElementById('ad-ops-newpass').value;
      if (newPass.length < 8) return showToast('Mật khẩu mới phải từ 8 ký tự.', 'error');
      try {
        const res = await apiFetch(`/accounts/ad/${encodeURIComponent(stk)}/reset-password`, {
          method: 'PATCH',
          body: JSON.stringify({ newPass }),
        });
        showToast(res.message || 'Đã đặt lại mật khẩu!', 'success');
        e.target.reset();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // PATCH /accounts/ad/{numberAccount}/role
    document.getElementById('form-acc-role').addEventListener('submit', async (e) => {
      e.preventDefault();
      const stk = document.getElementById('ad-ops-acc').value;
      const role = document.getElementById('ad-ops-role').value;
      try {
        const res = await apiFetch(`/accounts/ad/${encodeURIComponent(stk)}/role`, {
          method: 'PATCH',
          body: JSON.stringify({ role }),
        });
        showToast(res.message || 'Đã đổi vai trò tài khoản!', 'success');
        await loadAccountsAndCards();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // PATCH /accounts/ad/{numberAccount}/default-card
    document.getElementById('form-acc-defcard').addEventListener('submit', async (e) => {
      e.preventDefault();
      const stk = document.getElementById('ad-ops-acc').value;
      const numberCard = document.getElementById('ad-ops-defcard').value.trim();
      if (!numberCard) return showToast('Nhập số thẻ mặc định.', 'error');
      try {
        const res = await apiFetch(`/accounts/ad/${encodeURIComponent(stk)}/default-card`, {
          method: 'PATCH',
          body: JSON.stringify({ numberCard }),
        });
        showToast(res.message || 'Đã gán thẻ mặc định!', 'success');
        await loadAccountsAndCards();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // --- Card Panel Events ---
    document.getElementById('btn-open-card-create').addEventListener('click', () => openModal('modal-card-create'));
    document.getElementById('admin-card-search').addEventListener('input', renderCards);
    document.getElementById('chk-show-deleted-card').addEventListener('change', renderCards);

    document.getElementById('btn-ad-gen-card').addEventListener('click', () => {
      const rand = Array.from({ length: 10 }, () => Math.floor(Math.random() * 10)).join('');
      document.getElementById('ad-cc-number').value = `970415${rand}`;
    });

    // GET /cards/ad/{numberCard}
    document.getElementById('card-lookup-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const num = document.getElementById('admin-card-search').value.replace(/\s+/g, '');
      if (!num) return showToast('Nhập số thẻ cần tra cứu API.', 'error');
      try {
        const res = await apiFetch(`/cards/ad/${encodeURIComponent(num)}`);
        cards = Array.isArray(res?.data) ? res.data : [];
        document.getElementById('admin-card-search').value = '';
        renderCards();
        showToast(`Tìm thấy ${cards.length} bản ghi cho thẻ ${num}.`, 'success');
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    document.getElementById('btn-card-reset-list').addEventListener('click', async () => {
      document.getElementById('admin-card-search').value = '';
      await loadAccountsAndCards();
    });

    // POST /cards/ad/{numberAccount}
    document.getElementById('form-card-create-ad').addEventListener('submit', async (e) => {
      e.preventDefault();
      const stk = document.getElementById('ad-cc-account').value.trim();
      const payload = {
        passwordAccount: null,
        typeCard: document.getElementById('ad-cc-type').value,
        PIN: document.getElementById('ad-cc-pin').value.trim(),
        numberCard: document.getElementById('ad-cc-number').value.trim(),
      };
      if (!stk) return showToast('Nhập số tài khoản thụ hưởng.', 'error');
      if (!/^[0-9]{12,19}$/.test(payload.numberCard)) return showToast('Số thẻ phải gồm 12–19 chữ số.', 'error');
      if (!/^[0-9]{6}$/.test(payload.PIN)) return showToast('Mã PIN phải gồm 6 chữ số.', 'error');

      try {
        const res = await apiFetch(`/cards/ad/${encodeURIComponent(stk)}`, {
          method: 'POST',
          body: JSON.stringify(payload),
        });
        showToast(res.message || 'Phát hành thẻ thành công!', 'success');
        e.target.reset();
        closeModal('modal-card-create');
        await loadAccountsAndCards();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // PUT /cards/ad
    document.getElementById('form-card-edit-ad').addEventListener('submit', async (e) => {
      e.preventDefault();
      const payload = {
        numberCard: document.getElementById('ad-ce-number').value,
        gradeCard: document.getElementById('ad-ce-grade').value,
        effectivenessTime: Number(document.getElementById('ad-ce-eff').value),
        minLimitTrans: Number(document.getElementById('ad-ce-min').value),
        maxLimitTrans: Number(document.getElementById('ad-ce-max').value),
        feeTrans: Number(document.getElementById('ad-ce-fee').value),
        blocked: document.getElementById('ad-ce-blocked').checked,
      };
      try {
        const res = await apiFetch('/cards/ad', { method: 'PUT', body: JSON.stringify(payload) });
        showToast(res.message || 'Cập nhật cấu hình thẻ thành công!', 'success');
        closeModal('modal-card-edit');
        await loadAccountsAndCards();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // PATCH /cards/ad/{numberCard}/pin
    document.getElementById('form-card-pin-ad').addEventListener('submit', async (e) => {
      e.preventDefault();
      const num = document.getElementById('ad-ce-number').value;
      const pin = document.getElementById('ad-ce-pin').value.trim();
      if (!/^[0-9]{6}$/.test(pin)) return showToast('Mã PIN mới phải gồm 6 chữ số.', 'error');
      try {
        const res = await apiFetch(`/cards/ad/${encodeURIComponent(num)}/pin`, {
          method: 'PATCH',
          body: JSON.stringify({ pin }),
        });
        showToast(res.message || 'Đặt lại mã PIN thành công!', 'success');
        e.target.reset();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // --- Transactions Panel Events ---
    document.getElementById('btn-open-tx-create').addEventListener('click', () => openModal('modal-tx-create'));

    // GET /transactions/ad/search
    document.getElementById('tx-adv-search-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const params = new URLSearchParams();
      const add = (k, val) => {
        if (val !== undefined && val !== null && String(val).trim() !== '') {
          params.set(k, String(val).trim());
        }
      };
      add('id', document.getElementById('txf-id').value);
      add('numberAccount', document.getElementById('txf-account').value);
      add('numberCard', document.getElementById('txf-card').value);
      add('source', document.getElementById('txf-source').value);
      add('target', document.getElementById('txf-target').value);
      add('min', document.getElementById('txf-min').value);
      add('max', document.getElementById('txf-max').value);
      add('content', document.getElementById('txf-content').value);

      const startVal = document.getElementById('txf-start').value;
      const endVal = document.getElementById('txf-end').value;
      if (startVal) add('start', new Date(startVal).toISOString());
      if (endVal) add('end', new Date(endVal).toISOString());

      try {
        const qs = params.toString();
        const res = await apiFetch(`/transactions/ad/search${qs ? `?${qs}` : ''}`);
        transactions = Array.isArray(res?.data) ? res.data : [];
        renderTransactions();
        showToast(`Tìm thấy ${transactions.length} giao dịch.`, 'success');
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    document.getElementById('btn-tx-load-all').addEventListener('click', async () => {
      document.getElementById('tx-adv-search-form').reset();
      try {
        await loadAllTransactions();
        showToast('Đã tải lại toàn bộ giao dịch.', 'info');
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // POST /transactions/ad
    document.getElementById('form-tx-create-ad').addEventListener('submit', async (e) => {
      e.preventDefault();
      const accId = document.getElementById('ad-tx-acc').value;
      const cardSel = document.getElementById('ad-tx-card');
      const cardId = cardSel.value;
      const typeCard = cardSel.selectedOptions[0]?.dataset?.type || 'DEBIT';

      if (!accId || !cardId) return showToast('Vui lòng chọn tài khoản và thẻ.', 'error');

      const payload = {
        source: document.getElementById('ad-tx-source').value.trim(),
        target: document.getElementById('ad-tx-target').value.trim(),
        amount: Number(document.getElementById('ad-tx-amount').value),
        content: document.getElementById('ad-tx-content').value.trim() || 'Giao dịch quản trị GCB',
        time: new Date().toISOString(),
        account: { id: accId },
        card: { id: cardId, typeCard },
      };

      try {
        const res = await apiFetch('/transactions/ad', { method: 'POST', body: JSON.stringify(payload) });
        showToast(res.message || 'Đã ghi nhận bản ghi giao dịch!', 'success');
        e.target.reset();
        closeModal('modal-tx-create');
        await loadAllTransactions();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // --- Spendings Panel Events ---
    document.getElementById('btn-open-spend-create').addEventListener('click', () => openModal('modal-spend-create'));

    document.getElementById('spend-card-select').addEventListener('change', (e) => {
      if (e.target.value) {
        document.getElementById('spend-card-input').value = e.target.value;
        loadSpendingsByCard(e.target.value);
      }
    });

    // GET /spendings/ad?numberCard=...
    document.getElementById('spend-by-card-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const num =
        document.getElementById('spend-card-input').value.replace(/\s+/g, '') ||
        document.getElementById('spend-card-select').value;
      await loadSpendingsByCard(num);
    });

    // GET /spendings/ad/search?dateSpending=...&numberAccount=...
    document.getElementById('spend-search-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const acc = document.getElementById('spend-search-acc').value.trim();
      const rawDate = document.getElementById('spend-search-iso').value.trim();
      if (!acc || !rawDate) return showToast('Nhập đầy đủ STK và thời điểm ISO.', 'error');

      const parsed = new Date(rawDate);
      const iso = Number.isNaN(parsed.getTime()) ? rawDate : parsed.toISOString();

      try {
        const res = await apiFetch(
          `/spendings/ad/search?dateSpending=${encodeURIComponent(iso)}&numberAccount=${encodeURIComponent(acc)}`
        );
        spendings = Array.isArray(res?.data) ? res.data : [];
        renderSpendings();
        showToast(`Tìm thấy ${spendings.length} khoản chi tiêu.`, 'success');
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // POST /spendings/ad
    document.getElementById('form-spend-create-ad').addEventListener('submit', async (e) => {
      e.preventDefault();
      const cardSel = document.getElementById('ad-sp-card');
      const creditId = cardSel.value;
      const cardNum = cardSel.selectedOptions[0]?.dataset?.num || '';
      if (!creditId) return showToast('Hệ thống chưa có thẻ CREDIT nào để gắn chi tiêu.', 'error');

      const dateVal = document.getElementById('ad-sp-date').value;
      const payload = {
        amount: Number(document.getElementById('ad-sp-amount').value),
        dateSpending: dateVal ? new Date(dateVal).toISOString() : new Date().toISOString(),
        creditCard: { id: creditId },
      };

      try {
        const res = await apiFetch('/spendings/ad', { method: 'POST', body: JSON.stringify(payload) });
        showToast(res.message || 'Đã tạo khoản chi tiêu tín dụng!', 'success');
        e.target.reset();
        closeModal('modal-spend-create');
        if (cardNum) {
          document.getElementById('spend-card-input').value = cardNum;
          await loadSpendingsByCard(cardNum);
        }
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    loadAllAdminData();
  });
})();
