const copy = {
  ko: {
    title: '회원가입 | 하양 캠퍼스 마켓', brand: '하양 캠퍼스 마켓', back: '마켓으로 돌아가기',
    heading: '회원가입', intro: '효성캠퍼스에서 쓸 마켓 계정을 만들어 보세요.',
    username: '마켓 아이디', usernameHint: '로그인에 사용할 아이디를 3~20자로 입력하세요.',
    nickname: '닉네임', nicknameHint: '상품을 올리면 다른 이용자에게 표시되는 이름입니다.',
    password: '비밀번호', passwordHint: '6~64자의 새 비밀번호를 입력하세요.', confirmation: '비밀번호 확인',
    campusLabel: '이용 캠퍼스', campusName: '대구가톨릭대학교 효성캠퍼스 (하양)',
    privacy: '수업 프로젝트용 계정입니다. 학번, 학교 이메일, 포털 비밀번호는 받지 않습니다.',
    submit: '계정 만들기', submitting: '계정을 만들고 있어요…', already: '계정이 있으신가요?', signIn: '로그인',
    university: '대구가톨릭대학교', campusTitle: '하양에서 만나요.', region: '효성캠퍼스 · 경상북도 경산시 하양읍 하양로 13-13',
    meetTitle: '직거래 약속 장소', meetIntro: '거래할 때 찾기 쉬운 교내외 장소입니다.',
    union: '제1학생회관 앞', library: '중앙도서관 앞', station: '하양(대구가톨릭대학교)역', map: '효성캠퍼스 지도와 교통 안내 ↗',
    invalidNickname: '닉네임을 1~20자로 입력하세요.', mismatch: '비밀번호가 서로 다릅니다.',
    duplicate: '이미 사용 중인 아이디입니다. 다른 아이디를 입력하세요.', invalid: '입력한 내용을 확인해 주세요.',
    unavailable: '가입 요청을 처리하지 못했습니다. 잠시 후 다시 시도해 주세요.',
  },
  zh: {
    title: '注册 | 河阳校园集市', brand: '河阳校园集市', back: '返回集市',
    heading: '注册账号', intro: '创建一个用于晓星校区二手交易的集市账号。',
    username: '集市用户名', usernameHint: '填写 3–20 个字符，用于登录。',
    nickname: '昵称', nicknameHint: '发布商品时，其他用户会看到这个昵称。',
    password: '密码', passwordHint: '设定一个 6–64 字符的新密码。', confirmation: '确认密码',
    campusLabel: '使用校区', campusName: '大邱加图立大学晓星校区（河阳）',
    privacy: '这是课程项目账号。注册无需学号、学校邮箱或学校门户密码。',
    submit: '创建账号', submitting: '正在创建账号…', already: '已经有账号？', signIn: '登录',
    university: '大邱加图立大学', campusTitle: '在河阳见面。', region: '晓星校区 · 庆尚北道庆山市河阳邑河阳路 13-13',
    meetTitle: '当面交易地点', meetIntro: '这些校内外地标适合约定碰面地点。',
    union: '第一学生会馆门前', library: '中央图书馆门前', station: '河阳（大邱加图立大学）站', map: '晓星校区地图和交通指南 ↗',
    invalidNickname: '请填写 1–20 个字符的昵称。', mismatch: '两次输入的密码不一致。',
    duplicate: '用户名已被使用，请换一个。', invalid: '请检查填写的内容。',
    unavailable: '暂时无法注册，请稍后再试。',
  },
};

const form = document.getElementById('registration-form');
const errorMessage = document.getElementById('form-error');
const submitButton = document.getElementById('submit-registration');
const submitLabel = document.getElementById('submit-label');
const languageButtons = document.querySelectorAll('[data-language]');
const fields = form.elements;
let language = new URLSearchParams(location.search).get('lang') === 'zh' ? 'zh' : 'ko';
let errorKey = null;
let invalidField = null;

function renderLanguage() {
  document.documentElement.lang = language === 'zh' ? 'zh-CN' : 'ko';
  document.title = copy[language].title;
  for (const element of document.querySelectorAll('[data-text]')) {
    element.textContent = copy[language][element.dataset.text];
  }
  for (const button of languageButtons) {
    button.setAttribute('aria-pressed', String(button.dataset.language === language));
  }
  renderStatus();
}

function renderStatus() {
  errorMessage.hidden = !errorKey;
  errorMessage.textContent = errorKey ? copy[language][errorKey] : '';
  submitLabel.textContent = copy[language][submitButton.disabled ? 'submitting' : 'submit'];
}

function showError(key, field = null) {
  invalidField?.removeAttribute('aria-invalid');
  invalidField = field;
  errorKey = key;
  if (field) {
    field.setAttribute('aria-invalid', 'true');
    field.focus();
  }
  renderStatus();
}

function hasLength(value, min, max) {
  return value.length >= min && value.length <= max;
}

for (const button of languageButtons) {
  button.addEventListener('click', () => {
    language = button.dataset.language;
    const url = new URL(location.href);
    url.searchParams.set('lang', language);
    history.replaceState(null, '', url);
    renderLanguage();
  });
}

form.noValidate = true;
form.addEventListener('input', () => {
  if (errorKey) showError(null);
});

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  if (submitButton.disabled) return;
  const username = fields.username.value.trim();
  const nickname = fields.nickname.value.trim();
  const password = fields.password.value;

  if (!hasLength(username, 3, 20)) return showError('usernameHint', fields.username);
  if (!hasLength(nickname, 1, 20)) return showError('invalidNickname', fields.nickname);
  if (!hasLength(password, 6, 64) || !password.trim()) return showError('passwordHint', fields.password);
  if (password !== fields.confirmation.value) return showError('mismatch', fields.confirmation);

  submitButton.disabled = true;
  showError(null);
  try {
    const response = await fetch('/api/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, nickname, password }),
    });
    const result = await response.json();
    if (response.status === 409) return showError('duplicate', fields.username);
    if (response.status === 400) return showError('invalid');
    if (!response.ok || result.code !== 0 || !result.data?.token) return showError('unavailable');

    localStorage.setItem('cm_token', result.data.token);
    location.assign('/');
  } catch {
    showError('unavailable');
  } finally {
    submitButton.disabled = false;
    renderStatus();
  }
});

renderLanguage();
