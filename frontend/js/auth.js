(() => {
  function redirectByRole(role) {
    window.location.href = role === 'ADMIN' ? 'admin.html' : 'dashboard.html';
  }

  document.addEventListener('DOMContentLoaded', async () => {
    const { apiFetch, ensureSession, getSessionInfo, getRefreshToken, isSessionValid, saveSession, showToast } = window.GCB;

    // If session is valid OR user looks logged out (missing/expired accessToken) while refreshToken exists -> auto refresh & redirect
    const hadRefreshOnly = !isSessionValid() && Boolean(getRefreshToken());
    const existing = await ensureSession({ redirectOnFail: false });
    if (existing && existing.numberAccount) {
      if (hadRefreshOnly) {
        showToast('Đã tự động làm mới phiên từ Refresh Token!', 'success');
      }
      redirectByRole(existing.role);
      return;
    }

    const tabLogin = document.getElementById('tab-login');
    const tabRegister = document.getElementById('tab-register');
    const loginForm = document.getElementById('login-form');
    const registerForm = document.getElementById('register-form');
    const birthdayInput = document.getElementById('reg-birthday');

    // Enforce @Past constraint on date picker
    if (birthdayInput) {
      const yesterday = new Date(Date.now() - 86400000).toISOString().split('T')[0];
      birthdayInput.max = yesterday;
    }

    function setMode(mode) {
      const isLogin = mode === 'login';
      loginForm.classList.toggle('hidden', !isLogin);
      registerForm.classList.toggle('hidden', isLogin);

      tabLogin.setAttribute('aria-selected', String(isLogin));
      tabRegister.setAttribute('aria-selected', String(!isLogin));

      tabLogin.classList.toggle('bg-[#1558C9]', isLogin);
      tabLogin.classList.toggle('text-white', isLogin);
      tabLogin.classList.toggle('text-slate-400', !isLogin);

      tabRegister.classList.toggle('bg-[#1558C9]', !isLogin);
      tabRegister.classList.toggle('text-white', !isLogin);
      tabRegister.classList.toggle('text-slate-400', isLogin);
    }

    tabLogin.addEventListener('click', () => setMode('login'));
    tabRegister.addEventListener('click', () => setMode('register'));

    loginForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const numberAccount = document.getElementById('login-account').value.trim();
      const password = document.getElementById('login-password').value;

      if (!numberAccount || !password) {
        showToast('Vui lòng nhập đầy đủ số tài khoản và mật khẩu.', 'error');
        return;
      }

      const btn = document.getElementById('login-submit-btn');
      const prevText = btn.textContent;
      btn.disabled = true;
      btn.textContent = 'Đang xác thực...';

      try {
        const res = await apiFetch('/auth/login', {
          method: 'POST',
          skipAuth: true,
          body: JSON.stringify({ numberAccount, password }),
        });

        saveSession(res.data);
        const session = getSessionInfo();
        showToast(res.message || 'Đăng nhập GCB thành công!', 'success');
        setTimeout(() => redirectByRole(session?.role), 250);
      } catch (err) {
        showToast(err.message || 'Đăng nhập thất bại.', 'error');
      } finally {
        btn.disabled = false;
        btn.textContent = prevText;
      }
    });

    registerForm.addEventListener('submit', async (e) => {
      e.preventDefault();

      const payload = {
        numberAccount: document.getElementById('reg-account').value.trim(),
        passwordAccount: document.getElementById('reg-password').value,
        nameOwner: document.getElementById('reg-name').value.trim(),
        birthday: document.getElementById('reg-birthday').value,
        gender: document.getElementById('reg-gender').value,
        email: document.getElementById('reg-email').value.trim(),
        numberPhone: document.getElementById('reg-phone').value.trim(),
      };

      if (payload.numberAccount.length < 6 || payload.numberAccount.length > 30) {
        showToast('Số tài khoản phải từ 6 đến 30 ký tự.', 'error');
        return;
      }
      if (payload.passwordAccount.length < 8) {
        showToast('Mật khẩu phải có ít nhất 8 ký tự.', 'error');
        return;
      }
      if (!payload.nameOwner) {
        showToast('Vui lòng nhập họ và tên chủ tài khoản.', 'error');
        return;
      }
      if (!payload.birthday || new Date(payload.birthday) >= new Date(new Date().toDateString())) {
        showToast('Ngày sinh phải là một ngày trong quá khứ.', 'error');
        return;
      }
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(payload.email)) {
        showToast('Địa chỉ email không hợp lệ.', 'error');
        return;
      }
      if (!/^[0-9]{10}$/.test(payload.numberPhone)) {
        showToast('Số điện thoại phải gồm đúng 10 chữ số.', 'error');
        return;
      }

      const btn = document.getElementById('register-submit-btn');
      const prevText = btn.textContent;
      btn.disabled = true;
      btn.textContent = 'Đang khởi tạo tài khoản...';

      try {
        const res = await apiFetch('/accounts/register', {
          method: 'POST',
          skipAuth: true,
          body: JSON.stringify(payload),
        });
        showToast(res.message || 'Đăng ký thành công! Hãy đăng nhập vào GCB.', 'success');
        document.getElementById('login-account').value = payload.numberAccount;
        document.getElementById('login-password').value = '';
        registerForm.reset();
        setMode('login');
      } catch (err) {
        showToast(err.message || 'Đăng ký tài khoản thất bại.', 'error');
      } finally {
        btn.disabled = false;
        btn.textContent = prevText;
      }
    });
  });
})();
