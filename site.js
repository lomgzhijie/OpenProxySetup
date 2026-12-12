const translations = {
  en: {
    navDownload: "Download", docs: "First deployment", headline: "Deploy edgetunnel\nwithout a terminal",
    summary: "Deploy edgetunnel to your own Cloudflare Pages account with a Windows or Android wizard. No commands required.",
    heroDownload: "Download ↓", heroAndroid: "Android APK ↓", step1: "Authorize Cloudflare", step2: "Domain (optional)", step3: "Deploy your site",
    downloads: "Download OpenProxySetup", setup: "Windows installer", setupDesc: "Separate deployment and management, with multiple sites and password verification.", setupLink: "Download installer ↓",
    portable: "Portable edition", portableDesc: "Extract the full archive and run OpenProxySetup.exe.", portableLink: "Download portable ZIP ↓",
    cmd: "Classic CMD edition", cmdDesc: "Extract the full archive and run OpenProxySetup.cmd.", cmdLink: "Download CMD edition ↓",
    android: "Android stable release", androidDesc: "Android 8.0 or later. Authorize Cloudflare in your browser and manage multiple sites in the app.", androidLink: "Download Android APK ↓",
    faq: "Frequently asked questions", q1: "Which build should I download first?", a1: "On Windows, use the installer or run the portable edition from a folder. On Android, download the APK.",
    q2: "What do I need before deploying?", a2: "Use your own Cloudflare account. Check that your VPN or proxy can reach Cloudflare and DNSHE. Only custom domains require a DNSHE domain, API Key and API Secret.",
    releases: "Releases", issues: "Report an issue"
  },
  ja: {
    navDownload: "ダウンロード", docs: "初回デプロイの手順", headline: "コマンド不要で\nedgetunnel を公開",
    summary: "Windows・Android のウィザードで、自分の Cloudflare Pages にコマンド入力なしで edgetunnel をデプロイできます。",
    heroDownload: "ダウンロード ↓", heroAndroid: "Android APK ↓", step1: "Cloudflare を認証", step2: "ドメイン（任意）", step3: "サイトをデプロイ",
    downloads: "OpenProxySetup のダウンロード", setup: "インストーラー版", setupDesc: "デプロイと管理を分離。複数サイトの保存とパスワード検証に対応。", setupLink: "インストーラーを入手 ↓",
    portable: "ポータブル版", portableDesc: "すべて展開して「OpenProxySetup.exe」を実行します。", portableLink: "ポータブル ZIP を入手 ↓",
    cmd: "クラシック CMD 版", cmdDesc: "すべて展開して「OpenProxySetup.cmd」を実行します。", cmdLink: "CMD 版を入手 ↓",
    android: "Android 正式版", androidDesc: "Android 8.0 以降。ブラウザーで Cloudflare を認証し、アプリで複数のサイトを管理できます。", androidLink: "Android APK を入手 ↓",
    faq: "よくある質問", q1: "初めて使う場合はどの版を選べばよいですか？", a1: "Windows ではインストーラー版か、フォルダーから直接起動できるポータブル版を選べます。Android では APK をダウンロードしてください。",
    q2: "デプロイ前に何を準備しますか？", a2: "自分の Cloudflare アカウントを用意し、VPN またはプロキシ経由で Cloudflare と DNSHE に接続できることを確認します。DNSHE のドメイン、API Key、API Secret は独自ドメインを使う場合のみ必要です。",
    releases: "リリース", issues: "問題を報告"
  },
  ko: {
    navDownload: "다운로드", docs: "첫 배포 가이드", headline: "명령어 없이\nedgetunnel 배포",
    summary: "Windows 또는 Android 마법사로 명령어 입력 없이 내 Cloudflare Pages에 edgetunnel을 배포하세요.",
    heroDownload: "다운로드 ↓", heroAndroid: "Android APK ↓", step1: "Cloudflare 인증", step2: "도메인(선택)", step3: "사이트 배포",
    downloads: "OpenProxySetup 다운로드", setup: "설치 버전", setupDesc: "배포와 관리 페이지를 분리하고 다중 사이트 및 비밀번호 검증을 지원합니다.", setupLink: "설치 프로그램 다운로드 ↓",
    portable: "포터블 버전", portableDesc: "압축을 모두 풀고 OpenProxySetup.exe를 실행합니다.", portableLink: "포터블 ZIP 다운로드 ↓",
    cmd: "클래식 CMD 버전", cmdDesc: "압축을 모두 풀고 OpenProxySetup.cmd를 실행합니다.", cmdLink: "CMD 버전 다운로드 ↓",
    android: "Android 정식 버전", androidDesc: "Android 8.0 이상. 브라우저에서 Cloudflare를 인증하고 앱에서 여러 사이트를 관리할 수 있습니다.", androidLink: "Android APK 다운로드 ↓",
    faq: "자주 묻는 질문", q1: "처음에는 어떤 버전을 받으면 되나요?", a1: "Windows에서는 설치 버전이나 폴더에서 바로 실행하는 포터블 버전을 선택하세요. Android에서는 APK를 다운로드하세요.",
    q2: "배포 전에 무엇을 준비해야 하나요?", a2: "본인의 Cloudflare 계정과 Cloudflare 및 DNSHE에 접속할 수 있는 VPN 또는 프록시를 준비하세요. DNSHE 도메인, API Key, API Secret은 사용자 지정 도메인을 연결할 때만 필요합니다.",
    releases: "릴리스", issues: "문제 신고"
  }
};

const select = document.querySelector("#language");
const nodes = Array.from(document.querySelectorAll("[data-i]"));
const chinese = new Map(nodes.map(node => [node, node.innerHTML]));
const docsPaths = { "zh-CN": "docs/", en: "docs/en.html", ja: "docs/ja.html", ko: "docs/ko.html" };
const titles = {
  "zh-CN": "OpenProxySetup — edgetunnel · Windows 和 Android 部署向导",
  en: "OpenProxySetup — edgetunnel · Windows and Android Deployment Wizard",
  ja: "OpenProxySetup — edgetunnel · Windows・Android デプロイウィザード",
  ko: "OpenProxySetup — edgetunnel · Windows 및 Android 배포 마법사"
};

function changeLanguage(language) {
  const dictionary = translations[language];
  document.documentElement.lang = language;
  document.title = titles[language];
  select.value = language;
  for (const node of nodes) {
    if (dictionary) node.textContent = dictionary[node.dataset.i];
    else node.innerHTML = chinese.get(node);
  }
  for (const link of document.querySelectorAll(".docs")) {
    link.href = docsPaths[language];
  }
}

function readLanguage() {
  const query = new URLSearchParams(window.location.search).get("lang");
  if (Object.hasOwn(titles, query)) return query;
  try {
    const stored = localStorage.getItem("ops-language");
    if (Object.hasOwn(titles, stored)) return stored;
  } catch {}
  return "zh-CN";
}

changeLanguage(readLanguage());
select.addEventListener("change", () => {
  changeLanguage(select.value);
  try { localStorage.setItem("ops-language", select.value); } catch {}
  const url = new URL(window.location.href);
  url.searchParams.set("lang", select.value);
  history.replaceState(null, "", url);
});
