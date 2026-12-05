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

    let cards = [];
    let transactions = [];
    let selectedCardNumber = null;
    let currentOp = 'deposit';

    document.getElementById('nav-account-number').textContent = session.numberAccount;
    document.getElementById('kpi-account').textContent = session.numberAccount;
    if (session.role === 'ADMIN') {
      document.getElementById('nav-admin-link').classList.remove('hidden');
    }

    function getSelectedCard() {
      return cards.find((c) => c.numberCard === selectedCardNumber) || null;
    }

    function renderCards() {
      const grid = document.getElementById('cards-grid');
      const debitCards = cards.filter((c) => c.typeCard === 'DEBIT');
      const creditCards = cards.filter((c) => c.typeCard === 'CREDIT');
      const totalBalance = debitCards.reduce((sum, c) => sum + (Number(c.balance) || 0), 0);

      document.getElementById('kpi-total-balance').textContent = formatVND(totalBalance);
      document.getElementById('kpi-card-count').textContent = String(cards.length);
      document.getElementById('kpi-card-breakdown').textContent = `${debitCards.length} Debit • ${creditCards.length} Credit`;

      if (!cards.length) {
        grid.innerHTML = `
          <div class="glass-panel rounded-2xl p-8 text-center text-sm text-slate-300 sm:col-span-2 space-y-2">
            <p class="font-semibold text-white">Chưa có thẻ nào trên tài khoản GCB này.</p>
            <p class="text-xs text-slate-400">Hãy bấm "Xác thực TK" trên thanh điều hướng rồi chọn "Phát hành thẻ mới".</p>
          </div>`;
        updateSelectedCardUI();
        return;
      }

      if (!selectedCardNumber || !cards.some((c) => c.numberCard === selectedCardNumber)) {
        selectedCardNumber = cards[0].numberCard;
      }

      grid.innerHTML = cards
        .map((card) => {
          const isCredit = card.typeCard === 'CREDIT';
          const isSelected = card.numberCard === selectedCardNumber;
          const cardClass = [
            'bank-card cursor-pointer p-5 text-left w-full flex flex-col justify-between min-h-[208px]',
            isCredit ? 'bank-card-credit' : 'bank-card-debit',
            card.blocked ? 'bank-card-blocked' : '',
            isSelected ? 'bank-card-selected' : '',
          ]
            .filter(Boolean)
            .join(' ');

          const statusBadge = card.blocked
            ? '<span class="px-2.5 py-0.5 rounded-full bg-rose-500/25 border border-rose-400/50 text-rose-200 text-[11px] font-semibold">Đang khóa</span>'
            : '<span class="px-2.5 py-0.5 rounded-full badge-accent text-[11px]">Hoạt động</span>';

          const balanceVal =
            card.balance !== undefined && card.balance !== null
              ? formatVND(card.balance)
              : formatVND(0);

          return `
            <button type="button" data-card-number="${escapeHtml(card.numberCard)}" class="${cardClass}">
              <div class="flex items-start justify-between gap-2">
                <div>
                  <div class="flex items-center gap-1.5">
                    <span class="text-xs font-extrabold tracking-wider text-white">GCB</span>
                    <span class="text-white/40">|</span>
                    <span class="text-[11px] font-bold tracking-wide text-[#D4FF24]">GCA BANK</span>
                  </div>
                  <div class="text-[10px] uppercase tracking-widest text-blue-100/80 mt-0.5">
                    ${escapeHtml(card.typeCard)} • ${escapeHtml(card.gradeCard)}
                  </div>
                </div>
                ${statusBadge}
              </div>

              <div class="my-4">
                <div class="flex items-center gap-2.5">
                  <svg class="w-8 h-6 text-[#D4FF24] shrink-0" viewBox="0 0 36 24" fill="none" stroke="currentColor" stroke-width="1.6">
                    <rect x="1" y="1" width="34" height="22" rx="4" fill="rgba(212,255,36,0.14)"/>
                    <path d="M12 1v22M24 1v22M1 12h34"/>
                  </svg>
                  <span class="font-mono-num tabular-nums text-base sm:text-lg tracking-wider text-white font-semibold truncate">
                    ${escapeHtml(formatCardNumber(card.numberCard))}
                  </span>
                </div>
              </div>

              <div class="flex items-end justify-between gap-2 text-xs">
                <div>
                  <div class="text-[10px] uppercase tracking-wider text-blue-100/70">${isCredit ? 'Số dư / Hạn mức GD' : 'Số dư thẻ'}</div>
                  <div class="font-mono-num tabular-nums font-bold text-sm text-[#D4FF24]">${escapeHtml(isCredit ? formatVND(card.maxLimitTrans) : balanceVal)}</div>
                </div>
                <div class="text-right">
                  <div class="text-[10px] uppercase tracking-wider text-blue-100/70">Phí • Hiệu lực</div>
                  <div class="font-mono-num tabular-nums text-white/90">${escapeHtml(formatVND(card.feeTrans))} • ${escapeHtml(card.effectivenessTime)}Y</div>
                </div>
              </div>
            </button>`;
        })
        .join('');

      grid.querySelectorAll('[data-card-number]').forEach((btn) => {
        btn.addEventListener('click', () => {
          selectedCardNumber = btn.dataset.cardNumber;
          renderCards();
        });
      });

      updateSelectedCardUI();
    }

    async function updateSelectedCardUI() {
      const card = getSelectedCard();
      const indicator = document.getElementById('selected-card-indicator');
      const badge = document.getElementById('selected-card-type-badge');
      const kpiLabel = document.getElementById('kpi-selected-label');
      const kpiVal = document.getElementById('kpi-selected-value');
      const kpiSub = document.getElementById('kpi-selected-sub');

      updateOperationFormLabels();

      if (!card) {
        indicator.textContent = 'Chưa chọn thẻ';
        badge.classList.add('hidden');
        kpiVal.textContent = '—';
        kpiSub.textContent = 'Phát hành thẻ GCB để bắt đầu';
        renderSpendings([], null, null, false);
        return;
      }

      const isCredit = card.typeCard === 'CREDIT';
      indicator.textContent = formatCardNumber(card.numberCard);
      badge.classList.remove('hidden');
      badge.textContent = `${card.typeCard} • ${card.gradeCard}`;
      badge.className = isCredit
        ? 'px-2.5 py-1 rounded-full text-xs badge-accent'
        : 'px-2.5 py-1 rounded-full text-xs badge-secondary font-semibold';

      if (isCredit) {
        kpiLabel.textContent = 'Dư nợ thẻ Credit đang chọn';
        kpiSub.textContent = `Hạn mức GD: ${formatVND(card.minLimitTrans)} – ${formatVND(card.maxLimitTrans)}`;
        await loadCreditCardDetails(card);
      } else {
        kpiLabel.textContent = 'Số dư thẻ Debit đang chọn';
        kpiVal.textContent = formatVND(card.balance ?? 0);
        kpiSub.textContent = `GD: ${formatVND(card.minLimitTrans)} – ${formatVND(card.maxLimitTrans)} • Phí: ${formatVND(card.feeTrans)}`;
        renderSpendings([], card.numberCard, null, false);
      }
    }

    async function loadCreditCardDetails(card) {
      const kpiVal = document.getElementById('kpi-selected-value');
      if (card.blocked) {
        try {
          const spendRes = await apiFetch(`/spendings?numberCard=${encodeURIComponent(card.numberCard)}`);
          const spendings = Array.isArray(spendRes?.data) ? spendRes.data : [];
          kpiVal.textContent = formatVND(0);
          renderSpendings(spendings, card.numberCard, 0, true, card.blocked ? 'Thẻ đang khóa (chờ Admin kích hoạt)' : null);
        } catch {
          kpiVal.textContent = formatVND(0);
          renderSpendings([], card.numberCard, 0, true, 'Thẻ đang khóa (chờ Admin kích hoạt)');
        }
        return;
      }

      try {
        const [debtRes, spendRes] = await Promise.all([
          apiFetch(`/credit-cards/${encodeURIComponent(card.numberCard)}/debt`),
          apiFetch(`/credit-cards/${encodeURIComponent(card.numberCard)}/spendings`),
        ]);
        const debt = debtRes?.data ?? 0;
        const spendings = Array.isArray(spendRes?.data) ? spendRes.data : [];
        kpiVal.textContent = formatVND(debt);
        renderSpendings(spendings, card.numberCard, debt, true);
      } catch (err) {
        kpiVal.textContent = '—';
        renderSpendings([], card.numberCard, null, true, err.message);
      }
    }

    function renderSpendings(items, numberCard, debt, isCredit = false, noteMsg = null) {
      const tbody = document.getElementById('spending-table-body');
      const label = document.getElementById('spending-card-label');
      const debtBadge = document.getElementById('spending-debt-badge');

      if (!isCredit) {
        label.textContent = 'Chỉ áp dụng cho thẻ GCB Credit';
        debtBadge.classList.add('hidden');
        tbody.innerHTML = `<tr><td colspan="2" class="py-8 text-center text-slate-400 text-xs">Chọn một thẻ CREDIT để xem sao kê chi tiêu</td></tr>`;
        return;
      }

      label.textContent = `Thẻ ${formatCardNumber(numberCard)}`;
      if (debt !== null && debt !== undefined) {
        debtBadge.classList.remove('hidden');
        debtBadge.textContent = `Dư nợ: ${formatVND(debt)}`;
      } else {
        debtBadge.classList.add('hidden');
      }

      if (!items.length) {
        const msg = noteMsg || 'Chưa có khoản chi tiêu tín dụng nào';
        tbody.innerHTML = `<tr><td colspan="2" class="py-8 text-center text-slate-400 text-xs">${escapeHtml(msg)}</td></tr>`;
        return;
      }

      tbody.innerHTML = items
        .map(
          (s) => `
          <tr class="hover:bg-[#1558C9]/10 transition-colors">
            <td class="py-3 pr-2 text-xs text-slate-300 font-mono-num tabular-nums">${escapeHtml(formatDateTime(s.dateSpending))}</td>
            <td class="py-3 pl-2 text-right font-mono-num tabular-nums text-xs font-bold text-[#D4FF24]">${escapeHtml(formatVND(s.amount))}</td>
          </tr>`
        )
        .join('');
    }

    function renderTransactions(filterText = '') {
      const tbody = document.getElementById('tx-table-body');
      const query = filterText.trim().toLowerCase();

      const filtered = query
        ? transactions.filter((t) =>
            [t.source, t.target, t.numberCard, t.content, String(t.amount)]
              .filter(Boolean)
              .some((f) => String(f).toLowerCase().includes(query))
          )
        : transactions;

      document.getElementById('kpi-tx-count').textContent = String(transactions.length);
      const totalVol = transactions.reduce((sum, t) => sum + (Number(t.amount) || 0), 0);
      document.getElementById('kpi-tx-volume').textContent = `Tổng luân chuyển: ${formatVND(totalVol)}`;

      if (!filtered.length) {
        tbody.innerHTML = `<tr><td colspan="5" class="py-8 text-center text-slate-400 text-sm">Chưa có giao dịch nào phù hợp.</td></tr>`;
        return;
      }

      tbody.innerHTML = filtered
        .map(
          (t) => `
          <tr class="hover:bg-[#1558C9]/10 transition-colors">
            <td class="py-3 pr-3 text-xs text-slate-400 whitespace-nowrap font-mono-num tabular-nums">${escapeHtml(formatDateTime(t.time))}</td>
            <td class="py-3 px-3 text-xs font-mono-num tabular-nums text-slate-200 whitespace-nowrap">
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

    function updateOperationFormLabels() {
      const card = getSelectedCard();
      const isCredit = card?.typeCard === 'CREDIT';
      const txForm = document.getElementById('tx-form');
      const managePanel = document.getElementById('manage-card-panel');
      const targetWrap = document.getElementById('tx-target-wrap');
      const targetInput = document.getElementById('tx-target');
      const submitBtn = document.getElementById('tx-submit-btn');

      const isManage = currentOp === 'manage';
      txForm.classList.toggle('hidden', isManage);
      managePanel.classList.toggle('hidden', !isManage);

      if (isManage) return;

      const isTransfer = currentOp === 'transfer';
      targetWrap.classList.toggle('hidden', !isTransfer);
      targetInput.required = isTransfer;

      if (currentOp === 'deposit') {
        submitBtn.textContent = isCredit ? 'Thanh toán dư nợ GCB Credit' : 'Nạp tiền vào thẻ GCB Debit';
      } else if (currentOp === 'withdraw') {
        submitBtn.textContent = isCredit ? 'Chi tiêu / Rút tiền GCB Credit' : 'Rút tiền từ thẻ GCB Debit';
      } else {
        submitBtn.textContent = isCredit ? 'Chuyển khoản từ GCB Credit' : 'Chuyển khoản từ GCB Debit';
      }
    }

    async function loadDashboardData() {
      try {
        const [cardsRes, txRes] = await Promise.all([
          apiFetch('/cards'),
          apiFetch('/transactions'),
        ]);
        cards = Array.isArray(cardsRes?.data) ? cardsRes.data : [];
        transactions = Array.isArray(txRes?.data) ? txRes.data : [];
        renderCards();
        renderTransactions(document.getElementById('tx-search').value);
      } catch (err) {
        showToast(err.message || 'Không thể tải dữ liệu bảng điều khiển.', 'error');
      }
    }

    function openModal(id) {
      document.getElementById(id)?.classList.remove('hidden');
    }

    function closeModal(id) {
      document.getElementById(id)?.classList.add('hidden');
    }

    // Navbar & Modal bindings
    document.getElementById('btn-logout').addEventListener('click', logout);
    document.getElementById('btn-refresh-all').addEventListener('click', () => {
      loadDashboardData();
      showToast('Đang đồng bộ dữ liệu GCB...', 'info');
    });
    document.getElementById('btn-open-card-modal').addEventListener('click', () => openModal('modal-create-card'));
    document.getElementById('btn-open-auth-modal').addEventListener('click', () => openModal('modal-auth-account'));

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
        closeModal('modal-create-card');
        closeModal('modal-auth-account');
      }
    });

    // Random 16-digit GCB BIN card number helper
    document.getElementById('btn-gen-card-number').addEventListener('click', () => {
      const rand = Array.from({ length: 10 }, () => Math.floor(Math.random() * 10)).join('');
      document.getElementById('new-card-number').value = `970415${rand}`;
    });

    document.getElementById('tx-search').addEventListener('input', (e) => {
      renderTransactions(e.target.value);
    });

    // Operation tabs
    document.querySelectorAll('.op-tab').forEach((tab) => {
      tab.addEventListener('click', () => {
        currentOp = tab.dataset.opTab;
        document.querySelectorAll('.op-tab').forEach((btn) => {
          const active = btn.dataset.opTab === currentOp;
          btn.classList.toggle('bg-[#1558C9]', active);
          btn.classList.toggle('text-white', active);
          btn.classList.toggle('text-slate-400', !active);
        });
        updateOperationFormLabels();
      });
    });

    // Deposit / Withdraw / Transfer form
    document.getElementById('tx-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const card = getSelectedCard();
      if (!card) {
        showToast('Vui lòng phát hành và chọn một thẻ GCB trước.', 'error');
        return;
      }

      const amount = Number(document.getElementById('tx-amount').value);
      const pin = document.getElementById('tx-pin').value.trim();
      const content = document.getElementById('tx-content').value.trim();
      const target = document.getElementById('tx-target').value.trim();

      if (!amount || amount <= 0) {
        showToast('Số tiền giao dịch phải lớn hơn 0.', 'error');
        return;
      }
      if (!/^[0-9]{6}$/.test(pin)) {
        showToast('Mã PIN thẻ phải gồm đúng 6 chữ số.', 'error');
        return;
      }
      if (currentOp === 'transfer' && !target) {
        showToast('Vui lòng nhập số tài khoản người nhận.', 'error');
        return;
      }

      const prefix = card.typeCard === 'CREDIT' ? '/credit-cards' : '/debit-cards';
      const body = {
        amount,
        numberCard: card.numberCard,
        pin,
        content,
      };
      if (currentOp === 'transfer') {
        body.numberAccountTarget = target;
      }

      const btn = document.getElementById('tx-submit-btn');
      const prev = btn.textContent;
      btn.disabled = true;
      btn.textContent = 'Đang xử lý giao dịch...';

      try {
        const res = await apiFetch(`${prefix}/${currentOp}`, {
          method: 'POST',
          body: JSON.stringify(body),
        });
        showToast(res.message || 'Giao dịch GCB thành công!', 'success');
        e.target.reset();
        await loadDashboardData();
      } catch (err) {
        showToast(err.message || 'Giao dịch thất bại.', 'error');
      } finally {
        btn.disabled = false;
        btn.textContent = prev;
      }
    });

    // Set default card
    document.getElementById('default-card-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const card = getSelectedCard();
      const password = document.getElementById('default-card-pass').value;
      if (!card) return showToast('Vui lòng chọn thẻ.', 'error');
      if (!password) return showToast('Vui lòng nhập mật khẩu tài khoản.', 'error');

      try {
        const res = await apiFetch('/accounts/me/default-card', {
          method: 'PATCH',
          body: JSON.stringify({ numberCard: card.numberCard, password }),
        });
        showToast(res.message || 'Đã đặt thẻ mặc định thành công!', 'success');
        e.target.reset();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // Change PIN
    document.getElementById('change-pin-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const card = getSelectedCard();
      const pin = document.getElementById('change-pin-new').value.trim();
      const password = document.getElementById('change-pin-pass').value;
      if (!card) return showToast('Vui lòng chọn thẻ.', 'error');
      if (!/^[0-9]{6}$/.test(pin)) return showToast('Mã PIN mới phải gồm 6 chữ số.', 'error');
      if (!password) return showToast('Vui lòng nhập mật khẩu tài khoản.', 'error');

      try {
        const res = await apiFetch(`/cards/${encodeURIComponent(card.numberCard)}/pin`, {
          method: 'PATCH',
          body: JSON.stringify({ pin, password }),
        });
        showToast(res.message || 'Đổi mã PIN thành công!', 'success');
        e.target.reset();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // Block card
    document.getElementById('block-card-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const card = getSelectedCard();
      const password = document.getElementById('block-card-pass').value;
      if (!card) return showToast('Vui lòng chọn thẻ.', 'error');
      if (!password) return showToast('Vui lòng nhập mật khẩu tài khoản.', 'error');

      try {
        const res = await apiFetch(`/cards/${encodeURIComponent(card.numberCard)}/block`, {
          method: 'PATCH',
          body: JSON.stringify({ password }),
        });
        showToast(res.message || 'Đã khóa thẻ thành công!', 'success');
        e.target.reset();
        await loadDashboardData();
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    // Create card modal form
    document.getElementById('create-card-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const typeCard = document.getElementById('new-card-type').value;
      const numberCard = document.getElementById('new-card-number').value.trim();
      const PIN = document.getElementById('new-card-pin').value.trim();
      const passwordAccount = document.getElementById('new-card-password').value;

      if (!/^[0-9]{12,19}$/.test(numberCard)) {
        showToast('Số thẻ phải gồm 12 đến 19 chữ số.', 'error');
        return;
      }
      if (!/^[0-9]{6}$/.test(PIN)) {
        showToast('Mã PIN phải gồm đúng 6 chữ số.', 'error');
        return;
      }
      if (passwordAccount.length < 8) {
        showToast('Mật khẩu tài khoản phải từ 8 ký tự.', 'error');
        return;
      }

      const btn = document.getElementById('create-card-submit-btn');
      btn.disabled = true;
      try {
        const res = await apiFetch(`/cards?password=${encodeURIComponent(passwordAccount)}`, {
          method: 'POST',
          body: JSON.stringify({ passwordAccount, typeCard, PIN, numberCard }),
        });
        showToast(res.message || 'Phát hành thẻ GCB thành công!', 'success');
        e.target.reset();
        closeModal('modal-create-card');
        selectedCardNumber = numberCard;
        await loadDashboardData();
      } catch (err) {
        showToast(err.message, 'error');
      } finally {
        btn.disabled = false;
      }
    });

    // Authenticate account modal form
    document.getElementById('auth-account-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const password = document.getElementById('auth-acc-password').value;
      if (!password) {
        showToast('Vui lòng nhập mật khẩu tài khoản.', 'error');
        return;
      }

      const btn = document.getElementById('auth-acc-submit-btn');
      btn.disabled = true;
      try {
        const res = await apiFetch('/accounts/me/authenticate', {
          method: 'PATCH',
          body: JSON.stringify({ password }),
        });
        showToast(res.message || 'Xác thực tài khoản thành công!', 'success');
        e.target.reset();
        closeModal('modal-auth-account');
      } catch (err) {
        showToast(err.message, 'error');
      } finally {
        btn.disabled = false;
      }
    });

    loadDashboardData();
  });
})();
