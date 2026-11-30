# 🚀 PocketPilot

**Управляй своим Linux VPS и AI-агентом для кода прямо со смартфона.**
Чат с [OpenCode](https://opencode.ai), полноценный Git, SFTP-файловый менеджер, редактор кода, мультивкладочный SSH-терминал и проброс портов — в одном быстром Android-приложении без сторонних облаков и телеметрии.

> **PocketPilot** is an open-source Android client for [OpenCode](https://opencode.ai) with a full Git panel, SFTP file manager, code editor, multi-tab SSH terminal, and local port forwarding — working directly with your own VPS over SSH.

[![Latest Release](https://img.shields.io/github/v/release/renderr03/OPENCODE-APK-FOR-ANDROID-WITH-AI?label=release&color=00c896)](https://github.com/renderr03/OPENCODE-APK-FOR-ANDROID-WITH-AI/releases/latest)
![platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![license](https://img.shields.io/badge/license-MIT-blue)
![telemetry](https://img.shields.io/badge/telemetry-zero-success)

> ⚠️ Неофициальный клиент с открытым исходным кодом. Проект не аффилирован с командой OpenCode и не одобрен ею.

---

## ✨ Зачем нужен PocketPilot

Когда код живёт на VPS, а под рукой только телефон, обычно приходится жонглировать 3–4 приложениями: SSH-клиентом, SFTP-менеджером, редактором и веб-чатом с ИИ. **PocketPilot** объединяет весь цикл разработки в одном интерфейсе и подключается **напрямую к твоему серверу через зашифрованный SSH-туннель**:

- Поправить баг или дописать фичу в дороге голосом или по скриншоту.
- Проверить `git diff`, переключить ветку, сделать `commit` и `push` прямо с телефона.
- Пробросить порт dev-сервера (`localhost:3000`, `5173`, `8000`) и открыть живое превью сайта в браузере телефона.
- Следить за расходом токенов и стоимостью по дням, моделям и провайдерам.

---

## 📦 Возможности

### 🤖 AI-агент OpenCode (Чат)
- **Стриминг ответов (SSE)**, выбор агента (`build` / `plan` и др.) и модели, обработка запросов разрешений агента (`permission`).
- **Мобильный ввод**: голосовой ввод промпта, прикрепление скриншотов и фото (через Android Photo Picker, без разрешений на память), библиотека **шаблонов промптов** (свои + встроенные), прикрепление файлов проекта через `@`.
- **Рабочие пространства**: выбор папки проекта через SFTP-браузер, создание папок, история недавних проектов для каждого сервера.
- **Удобство и контроль**: время и длительность ответа, копирование сообщений и блоков кода, просмотр diff изменений, диагностика при таймауте модели.
- **Учёт токенов и стоимости**: счётчик токенов под ответами, индикатор заполнения контекста (с предупреждением >80%), аналитика «Использование» по дням / моделям / провайдерам и **экспорт в CSV**.
- **Своя модель и установка OpenCode в 1 клик**: мастер установки `opencode serve` как `systemd`-службы с автозапуском и паролем, а также подключение любого OpenAI-совместимого провайдера с указанием цены за 1M токенов.

### 🔀 Git-панель
- Встроена во вкладку **«Файлы»** и доступна по клику на бейдж ветки прямо из чата.
- Просмотр изменённых, staged и untracked файлов, цветной unified diff, выборочный `stage` / `unstage` и безопасный откат файла.
- `Commit` (с поддержкой `--amend` и авто-stage), `Fetch`, `Pull`, `Push`, переключение и создание веток, история последних коммитов.

### 🌐 Проброс портов (Port Forwarding)
- Автопоиск слушающих TCP-портов на сервере (`ss` / `netstat`) + ручное добавление правил (`127.0.0.1:local → remote`).
- Открытие локального превью веб-проекта в браузере телефона в 1 тап, копирование URL, автоматическое восстановление пробросов при переподключении SSH.

### 📁 SFTP-файлы и Редактор кода
- Навигация, сортировка, глобальный поиск по имени и содержимому файлов (с переходом прямо к нужной строке), копирование, перемещение, удаление, `chmod`, очередь загрузок и скачиваний.
- Редактор кода: подсветка синтаксиса, **поиск и замена**, **переход к строке (`Стр:Кол`)**, Undo/Redo, дублирование строки, панель спецсимволов и защита от перезаписи конфликтующих изменений.

### 💻 SSH-терминал
- **Мультивкладки терминала**, автоподключение к `tmux`, быстрое меню команд `tmux` (`^B c/n/p/w/d`).
- **Поиск по выводу терминала** с подсветкой и навигацией по совпадениям.
- Расширенная панель спецклавиш (`Ctrl`, `Alt`, `Esc`, `Tab`, стрелки, `|`, `/`, `~`, `-`, `_`) и список быстрых команд (**сниппетов**).

### 🔐 Безопасность и автономность
- **Быстрый старт**: вставка готовой команды `ssh user@host -p 22` прямо из буфера обмена, встроенный генератор ключей **Ed25519 / RSA 4096**.
- **Android Keystore**: пароли и приватные SSH-ключи шифруются аппаратным ключом устройства.
- **Проверка Host Key** (защита от MITM с предупреждением при смене ключа).
- **Биометрическая блокировка** (отпечаток / PIN устройства) и защита экрана от скриншотов (`FLAG_SECURE`).
- **Зашифрованный экспорт/импорт профилей** в файл `.ppbackup` с паролем.
- **Фоновая работа**: Foreground Service, автопереподключение SSH и push-уведомления «Агент закончил» / «Нужно разрешение агента».
- **Самообновление** прямо из GitHub Releases.

---

## 🔧 Архитектура

```text
Телефон (PocketPilot) ── Зашифрованный SSH-туннель ──▶ Твой Linux VPS
                                                         ├─ opencode serve (127.0.0.1:4096)
                                                         ├─ Git / SFTP / PTY-терминал
                                                         └─ Dev-серверы (проброс портов)
```

Порт OpenCode наружу открывать **не нужно** — весь трафик идёт внутри SSH-туннеля. Никаких посредников, аналитики и облачного хранения твоих ключей.

---

## 📲 Установка

1. Перейди в раздел [**Releases**](https://github.com/renderr03/OPENCODE-APK-FOR-ANDROID-WITH-AI/releases/latest).
2. Скачай актуальный `app-debug.apk`.
3. Разреши установку из браузера и установи приложение.

Далее PocketPilot сам проверит наличие обновлений и предложит обновиться в один клик.

---

## 🖥️ Подготовка сервера (2 минуты)

1. Добавь свой VPS в PocketPilot (можно просто вставить строку `ssh root@IP -p 22`).
2. Подключись к серверу и нажми **«Установить и настроить OpenCode»** на вкладке «Чат» — мастер сам установит OpenCode и настроит `systemd`.

Ручная установка на сервере (если предпочитаешь сам):
```bash
curl -fsSL https://opencode.ai/install | bash
opencode serve --port 4096
```

---

## 🇬🇧 Quick Overview (English)

**PocketPilot** turns your Android phone into a self-hosted mobile dev workspace connected to your Linux VPS over SSH:
- **OpenCode AI Agent Chat**: SSE streaming, voice input, image attachments, prompt templates, diff viewer, token & cost analytics, 1-click server installer, and custom OpenAI-compatible providers.
- **Git Panel**: branch switcher, status, colorized diff, stage/unstage, commit, fetch/pull/push, commit history.
- **SSH Port Forwarding**: auto-discover listening VPS ports and preview web apps on your phone browser.
- **SFTP + Code Editor + Multi-tab Terminal**: syntax highlighting, find/replace, go-to-line, tmux quick actions, output search, snippets.
- **Privacy-first**: Android Keystore secret encryption, SSH host-key verification, biometric lock, encrypted `.ppbackup` export, zero telemetry.

Download the latest APK from [GitHub Releases](https://github.com/renderr03/OPENCODE-APK-FOR-ANDROID-WITH-AI/releases/latest).

---

## 🤝 Сообщество и поддержка

- Баги, идеи и предложения — в [GitHub Issues](https://github.com/renderr03/OPENCODE-APK-FOR-ANDROID-WITH-AI/issues).
- Pull Request'ы приветствуются!
- Поддержать разработку: **[Boosty](https://boosty.to/renderr03/donate)** ☕

## 📄 Лицензия

[MIT](LICENSE)
