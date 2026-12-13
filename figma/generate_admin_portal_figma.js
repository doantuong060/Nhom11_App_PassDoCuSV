// ============================================================================
// UniTrade - Admin Portal Figma Generator (Code Runner v2 / Figma Plugin API)
// Dong bo 100% giao dien Android (AppPassCSinhVin_Nhom11) sang Figma Frames (412px)
// Cach chay: Mo plugin "UX Hero: Code Runner" -> Dan toan bo code -> Nhan Run (Ctrl+Enter)
// ============================================================================

const DS = {
  bg: '#F2FCF4',
  surface: '#FFFFFF',
  surfaceVar: '#ECF6EE',
  surfaceSlate: '#F8FAFC',
  primary: '#006C4A',
  primaryDark: '#005237',
  primaryAccent: '#00B47E',
  primaryContainer: '#A0F4CA',
  primarySoft: '#E8F8F1',
  outline: '#DBE5DD',
  outlineSlate: '#E2E8F0',
  textPrimary: '#141E19',
  textSecondary: '#3D4A42',
  textTertiary: '#6D7A71',
  slate: '#64748B',
  error: '#BA1A1A',
  errorDark: '#93000A',
  errorBg: '#FFF1F0',
  errorBorder: '#FFDAD6',
  warning: '#825100',
  warningAmber: '#B45309',
  warningBg: '#FFFBEB',
  warningBorder: '#FDE68A',
  info: '#0051D5',
  infoBg: '#EAEDFF',
  indigoBar: '#4C66FF',
  white: '#FFFFFF',
};

function rgb(hex) {
  const clean = hex.replace('#', '');
  const full = clean.length === 3
    ? clean.split('').map(c => c + c).join('')
    : clean;
  const num = parseInt(full, 16);
  return {
    r: ((num >> 16) & 255) / 255,
    g: ((num >> 8) & 255) / 255,
    b: (num & 255) / 255,
  };
}

function solid(hex, opacity = 1) {
  return [{ type: 'SOLID', color: rgb(hex), opacity }];
}

const FONTS = { Regular: null, Medium: null, SemiBold: null, Bold: null };

async function initFonts() {
  const candidates = {
    Regular: [['Inter', 'Regular'], ['Roboto', 'Regular']],
    Medium: [['Inter', 'Medium'], ['Roboto', 'Medium'], ['Inter', 'Regular']],
    SemiBold: [['Inter', 'Semi Bold'], ['Inter', 'SemiBold'], ['Inter', 'Bold'], ['Roboto', 'Medium']],
    Bold: [['Inter', 'Bold'], ['Roboto', 'Bold'], ['Inter', 'Regular']],
  };
  for (const key of Object.keys(candidates)) {
    for (const [family, style] of candidates[key]) {
      try {
        await figma.loadFontAsync({ family, style });
        FONTS[key] = { family, style };
        break;
      } catch (e) {}
    }
  }
  if (!FONTS.Regular) {
    const avail = await figma.listAvailableFontsAsync();
    const pick = avail.find(f => f.fontName.style === 'Regular') || avail[0];
    await figma.loadFontAsync(pick.fontName);
    FONTS.Regular = FONTS.Medium = FONTS.SemiBold = FONTS.Bold = pick.fontName;
  } else {
    for (const key of Object.keys(FONTS)) {
      if (!FONTS[key]) FONTS[key] = FONTS.Regular;
    }
  }
}

function append(parent, child, opts = {}) {
  parent.appendChild(child);
  if (parent.layoutMode && parent.layoutMode !== 'NONE') {
    if (opts.fillW) child.layoutSizingHorizontal = 'FILL';
    if (opts.fillH) child.layoutSizingVertical = 'FILL';
    if (opts.grow) child.layoutGrow = opts.grow;
  }
  return child;
}

function autoFrame(name, opts = {}) {
  const f = figma.createFrame();
  f.name = name;
  f.layoutMode = opts.dir || 'VERTICAL';
  f.primaryAxisSizingMode = opts.mainSize || 'AUTO';
  f.counterAxisSizingMode = opts.crossSize || 'AUTO';
  f.itemSpacing = opts.gap ?? 0;
  f.paddingTop = opts.pt ?? opts.py ?? opts.p ?? 0;
  f.paddingBottom = opts.pb ?? opts.py ?? opts.p ?? 0;
  f.paddingLeft = opts.pl ?? opts.px ?? opts.p ?? 0;
  f.paddingRight = opts.pr ?? opts.px ?? opts.p ?? 0;
  if (opts.align) f.counterAxisAlignItems = opts.align;
  if (opts.justify) f.primaryAxisAlignItems = opts.justify;
  if (opts.fills !== undefined) f.fills = opts.fills;
  else f.fills = [];
  if (opts.stroke) {
    f.strokes = solid(opts.stroke, opts.strokeOpacity ?? 1);
    f.strokeWeight = opts.strokeW ?? 1;
  }
  if (opts.r !== undefined) f.cornerRadius = opts.r;
  if (opts.clip !== undefined) f.clipsContent = opts.clip;
  if (opts.w !== undefined && opts.h !== undefined) {
    f.resize(opts.w, opts.h);
  } else if (opts.w !== undefined) {
    f.resize(opts.w, Math.max(f.height, 40));
  } else if (opts.h !== undefined) {
    f.resize(Math.max(f.width, 40), opts.h);
  }
  if (opts.shadow) {
    try {
      f.effects = [{
        type: 'DROP_SHADOW',
        color: { r: 0.08, g: 0.12, b: 0.1, a: 0.06 },
        offset: { x: 0, y: 2 },
        radius: 8,
        spread: 0,
        visible: true,
        blendMode: 'NORMAL',
      }];
    } catch (_) {}
  }
  return f;
}

function txt(str, size = 12, colorHex = DS.textPrimary, weight = 'Regular', opts = {}) {
  const t = figma.createText();
  t.fontName = FONTS[weight] || FONTS.Regular;
  t.fontSize = size;
  t.characters = String(str);
  t.fills = solid(colorHex);
  if (opts.align) t.textAlignHorizontal = opts.align;
  if (opts.strike) t.textDecoration = 'STRIKETHROUGH';
  if (opts.fillW) t.textAutoResize = 'HEIGHT';
  else t.textAutoResize = 'WIDTH_AND_HEIGHT';
  if (opts.lh) t.lineHeight = { unit: 'PIXELS', value: opts.lh };
  return t;
}

function addTxt(parent, str, size, colorHex, weight, opts = {}) {
  const t = txt(str, size, colorHex, weight, opts);
  return append(parent, t, opts);
}

function rectBox(name, w, h, colorHex, r = 8, strokeHex = null) {
  const rect = figma.createRectangle();
  rect.name = name;
  rect.resize(w, h);
  rect.fills = solid(colorHex);
  rect.cornerRadius = r;
  if (strokeHex) {
    rect.strokes = solid(strokeHex);
    rect.strokeWeight = 1;
  }
  return rect;
}

function badge(label, bgHex, textHex, strokeHex = null, r = 8, px = 8, py = 4, fontSize = 10.5) {
  const b = autoFrame(`Badge: ${label}`, {
    dir: 'HORIZONTAL',
    px,
    py,
    r,
    fills: solid(bgHex),
    stroke: strokeHex,
    align: 'CENTER',
    justify: 'CENTER',
  });
  addTxt(b, label, fontSize, textHex, 'Bold');
  return b;
}

function btn(label, bgHex, textHex, strokeHex = null, h = 40, r = 10, fontSize = 12) {
  const b = autoFrame(`Btn: ${label}`, {
    dir: 'HORIZONTAL',
    mainSize: 'AUTO',
    crossSize: 'FIXED',
    px: 14,
    h,
    r,
    fills: solid(bgHex),
    stroke: strokeHex,
    align: 'CENTER',
    justify: 'CENTER',
  });
  addTxt(b, label, fontSize, textHex, 'Bold', { align: 'CENTER' });
  return b;
}

function divider(colorHex = DS.outline) {
  const d = figma.createRectangle();
  d.name = 'Divider';
  d.resize(380, 1);
  d.fills = solid(colorHex);
  return d;
}

function statusBar() {
  const sb = autoFrame('Android Status Bar', {
    dir: 'HORIZONTAL',
    crossSize: 'FIXED',
    h: 32,
    px: 18,
    fills: solid(DS.surface),
    align: 'CENTER',
    justify: 'SPACE_BETWEEN',
  });
  addTxt(sb, '15:45', 12, DS.textPrimary, 'SemiBold');
  addTxt(sb, '5G   Wi-Fi   100%', 11, DS.textSecondary, 'Medium');
  return sb;
}

function adminHeader(title, subtitle, rightBtnLabel = 'Về Sinh viên', extraIcon = null) {
  const h = autoFrame('Admin Top Header', {
    dir: 'HORIZONTAL',
    px: 16,
    py: 12,
    gap: 10,
    fills: solid(DS.surface),
    align: 'CENTER',
  });

  const leftWrap = autoFrame('Header Title Wrap', {
    dir: 'HORIZONTAL',
    gap: 10,
    align: 'CENTER',
  });
  const backBox = autoFrame('Back Icon', {
    dir: 'HORIZONTAL',
    mainSize: 'FIXED',
    crossSize: 'FIXED',
    w: 32,
    h: 32,
    r: 8,
    fills: solid(DS.surfaceVar),
    align: 'CENTER',
    justify: 'CENTER',
  });
  addTxt(backBox, '←', 15, DS.textPrimary, 'Bold');
  append(leftWrap, backBox);

  const titles = autoFrame('Title Stack', { dir: 'VERTICAL', gap: 2 });
  addTxt(titles, title, 17, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(titles, subtitle, 11, DS.primary, 'Bold', { fillW: true });
  append(leftWrap, titles, { fillW: true, grow: 1 });
  append(h, leftWrap, { fillW: true, grow: 1 });

  if (extraIcon) {
    const iconBox = autoFrame('Extra Action', {
      dir: 'HORIZONTAL',
      mainSize: 'FIXED',
      crossSize: 'FIXED',
      w: 34,
      h: 34,
      r: 8,
      fills: solid(DS.surfaceSlate),
      stroke: DS.outline,
      align: 'CENTER',
      justify: 'CENTER',
    });
    addTxt(iconBox, extraIcon, 13, DS.primary, 'Bold');
    append(h, iconBox);
  }

  const switchPill = autoFrame('Btn Switch Student', {
    dir: 'HORIZONTAL',
    mainSize: 'AUTO',
    crossSize: 'FIXED',
    h: 32,
    px: 10,
    gap: 5,
    r: 8,
    fills: solid(DS.primary),
    align: 'CENTER',
    justify: 'CENTER',
  });
  addTxt(switchPill, rightBtnLabel, 11, DS.white, 'Bold');
  append(h, switchPill);

  return h;
}

function searchBar(hint) {
  const s = autoFrame('Search Input', {
    dir: 'HORIZONTAL',
    crossSize: 'FIXED',
    h: 40,
    px: 12,
    gap: 8,
    r: 12,
    fills: solid(DS.surfaceVar),
    stroke: DS.outline,
    align: 'CENTER',
  });
  addTxt(s, 'Tìm:', 11.5, DS.primary, 'Bold');
  addTxt(s, hint, 12.5, DS.textTertiary, 'Regular', { fillW: true, grow: 1 });
  return s;
}

function chipRow(items) {
  const row = autoFrame('Filter Chips Row', {
    dir: 'HORIZONTAL',
    gap: 8,
    align: 'CENTER',
    clip: true,
  });
  for (const [label, selected] of items) {
    const chip = autoFrame(`Chip: ${label}`, {
      dir: 'HORIZONTAL',
      crossSize: 'FIXED',
      h: 32,
      px: 12,
      r: 8,
      fills: solid(selected ? DS.primarySoft : DS.surface),
      stroke: selected ? DS.primary : DS.outline,
      align: 'CENTER',
      justify: 'CENTER',
    });
    addTxt(chip, label, 12, selected ? DS.primaryDark : DS.textSecondary, selected ? 'Bold' : 'Medium');
    append(row, chip);
  }
  return row;
}

function card(name, opts = {}) {
  return autoFrame(name, {
    dir: 'VERTICAL',
    p: opts.p ?? 14,
    gap: opts.gap ?? 10,
    r: opts.r ?? 14,
    fills: solid(opts.bg ?? DS.surface),
    stroke: opts.stroke ?? DS.outline,
    strokeW: 1,
    shadow: opts.shadow ?? false,
  });
}

function adminBottomNav(activeIndex) {
  const tabs = [
    ['Tổng quan', '□'],
    ['Kiểm duyệt', '✓'],
    ['Sinh viên', '◎'],
    ['Báo cáo', '!'],
    ['Hệ thống', '⚙'],
  ];
  const bar = autoFrame('Admin Bottom Nav (5 Tabs)', {
    dir: 'HORIZONTAL',
    crossSize: 'FIXED',
    h: 68,
    px: 6,
    py: 6,
    fills: solid(DS.surface),
    stroke: DS.outline,
    align: 'CENTER',
  });
  tabs.forEach(([label, icon], idx) => {
    const active = idx === activeIndex;
    const item = autoFrame(`Nav: ${label}`, {
      dir: 'VERTICAL',
      gap: 4,
      py: 6,
      r: 10,
      fills: active ? solid(DS.primarySoft) : [],
      align: 'CENTER',
      justify: 'CENTER',
    });
    const dot = autoFrame('Icon Box', {
      dir: 'HORIZONTAL',
      mainSize: 'FIXED',
      crossSize: 'FIXED',
      w: 24,
      h: 24,
      r: 6,
      fills: active ? solid(DS.primary) : solid(DS.surfaceVar),
      align: 'CENTER',
      justify: 'CENTER',
    });
    addTxt(dot, icon, 11, active ? DS.white : DS.slate, 'Bold');
    append(item, dot);
    addTxt(item, label, 10.5, active ? DS.primaryDark : DS.slate, active ? 'Bold' : 'Medium');
    append(bar, item, { fillW: true, grow: 1 });
  });
  return bar;
}

function phoneScreen(name) {
  const screen = autoFrame(name, {
    dir: 'VERTICAL',
    mainSize: 'AUTO',
    crossSize: 'FIXED',
    w: 412,
    r: 24,
    fills: solid(DS.bg),
    stroke: DS.outline,
    strokeW: 2,
    clip: true,
    shadow: true,
  });
  append(screen, statusBar(), { fillW: true });
  return screen;
}

// ============================================================================
// BUILDER 0: Student Profile -> Switch Admin Entry & Modal
// ============================================================================
function buildScreen0_StudentSwitch() {
  const screen = phoneScreen('0. UniTrade - Chuyển đổi sang Cổng Admin (Từ Hồ sơ SV)');
  const hdr = autoFrame('Profile Header', {
    dir: 'HORIZONTAL',
    px: 16,
    py: 14,
    fills: solid(DS.primary),
    align: 'CENTER',
    gap: 12,
  });
  const av = autoFrame('Avatar', {
    dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED',
    w: 46, h: 46, r: 12, fills: solid(DS.primaryContainer), align: 'CENTER', justify: 'CENTER',
  });
  addTxt(av, 'LH', 16, DS.primaryDark, 'Bold');
  append(hdr, av);
  const pInfo = autoFrame('Student Info', { dir: 'VERTICAL', gap: 2 });
  addTxt(pInfo, 'Lê Văn Hải', 16, DS.white, 'Bold', { fillW: true });
  addTxt(pInfo, 'MSSV: 2415053122316 • ĐH Sư phạm Kỹ thuật', 11.5, DS.primaryContainer, 'Medium', { fillW: true });
  append(hdr, pInfo, { fillW: true, grow: 1 });
  append(hdr, badge('ĐÃ XÁC MINH', DS.white, DS.primaryDark, null, 8, 8, 4, 10));
  append(screen, hdr, { fillW: true });

  const body = autoFrame('Body', { dir: 'VERTICAL', p: 16, gap: 14 });
  addTxt(body, 'CỔNG QUẢN TRỊ & ĐỒNG BỘ', 11, DS.textTertiary, 'Bold', { fillW: true });

  const menuCard = card('Menu Chuyển Đổi Admin', { p: 14, gap: 10 });
  const row = autoFrame('menuSwitchToAdmin', { dir: 'HORIZONTAL', gap: 12, align: 'CENTER' });
  const shield = autoFrame('Shield Icon', {
    dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED',
    w: 40, h: 40, r: 10, fills: solid(DS.primarySoft), stroke: DS.primary, align: 'CENTER', justify: 'CENTER',
  });
  addTxt(shield, 'AD', 13, DS.primaryDark, 'Bold');
  append(row, shield);

  const rowTxt = autoFrame('Row Texts', { dir: 'VERTICAL', gap: 2 });
  addTxt(rowTxt, 'Chuyển đổi sang tài khoản Admin', 14, DS.primaryDark, 'Bold', { fillW: true });
  addTxt(rowTxt, 'Đồng bộ Room DB • 11 mục đang chờ duyệt', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(row, rowTxt, { fillW: true, grow: 1 });
  append(row, badge('Mở Admin', DS.primary, DS.white, null, 8, 10, 5, 11));
  append(menuCard, row, { fillW: true });
  append(body, menuCard, { fillW: true });

  // Confirmation Dialog Preview
  const modal = card('Dialog Xác nhận Chuyển Vai trò', { p: 16, gap: 12, stroke: DS.primary, shadow: true });
  append(modal, badge('CHUYỂN QUYỀN TRUY CẬP', DS.primarySoft, DS.primaryDark, null, 8, 8, 4, 10));
  addTxt(modal, 'Chuyển sang tài khoản Quản trị viên?', 15, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(modal, 'Hệ thống sẽ giữ ID sinh viên hiện tại (u_default) để bạn quay lại bất cứ lúc nào từ nút "Về Sinh viên" hoặc Tab Hệ thống.', 12, DS.textSecondary, 'Regular', { fillW: true });

  const sumBox = autoFrame('Summary Box', { dir: 'VERTICAL', p: 10, gap: 4, r: 10, fills: solid(DS.surfaceVar) });
  addTxt(sumBox, '• Tài khoản Admin: admin@ute.udn.vn (u_admin)', 11.5, DS.textPrimary, 'Medium', { fillW: true });
  addTxt(sumBox, '• Tin chờ duyệt: 9 bài/combo · Thẻ SV: 2 · Tố cáo: 2', 11.5, DS.primaryDark, 'Bold', { fillW: true });
  append(modal, sumBox, { fillW: true });

  const actRow = autoFrame('Actions', { dir: 'HORIZONTAL', gap: 10 });
  append(actRow, btn('Ở lại Sinh viên', DS.surface, DS.textPrimary, DS.outline, 40, 10, 12), { fillW: true, grow: 1 });
  append(actRow, btn('Vào Cổng Admin', DS.primary, DS.white, null, 40, 10, 12), { fillW: true, grow: 1.2 });
  append(modal, actRow, { fillW: true });
  append(body, modal, { fillW: true });

  append(screen, body, { fillW: true });
  return screen;
}

// ============================================================================
// BUILDER 1: Admin Dashboard Overview (Tab 1)
// ============================================================================
function buildScreen1_Dashboard() {
  const screen = phoneScreen('1. UniTrade Admin - Dashboard Tổng quan (Tab 1)');

  // Top Header
  const top = autoFrame('Top Bar', {
    dir: 'HORIZONTAL', px: 16, py: 12, gap: 8, fills: solid(DS.surface), align: 'CENTER',
  });
  const brandIcon = autoFrame('Brand', {
    dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED',
    w: 36, h: 36, r: 10, fills: solid(DS.primary), align: 'CENTER', justify: 'CENTER',
  });
  addTxt(brandIcon, 'UT', 13, DS.white, 'Bold');
  append(top, brandIcon);

  const brandCol = autoFrame('Brand Text', { dir: 'VERTICAL', gap: 2 });
  const topTitleRow = autoFrame('Brand Title Row', { dir: 'HORIZONTAL', gap: 6, align: 'CENTER' });
  addTxt(topTitleRow, 'UniTrade', 15, DS.textPrimary, 'Bold');
  append(topTitleRow, badge('ADMIN', DS.primarySoft, DS.primaryDark, null, 6, 6, 2, 9.5));
  append(brandCol, topTitleRow);
  addTxt(brandCol, 'Dashboard Tổng quan', 11, DS.textSecondary, 'Medium', { fillW: true });
  append(top, brandCol, { fillW: true, grow: 1 });

  const notifBtn = autoFrame('Notif', {
    dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED',
    w: 34, h: 34, r: 8, fills: solid(DS.surfaceSlate), stroke: DS.outline, align: 'CENTER', justify: 'CENTER',
  });
  addTxt(notifBtn, '2', 11.5, DS.error, 'Bold');
  append(top, notifBtn);

  const swBtn = btn('Về Sinh viên', DS.primary, DS.white, null, 32, 8, 11);
  swBtn.primaryAxisSizingMode = 'AUTO';
  append(top, swBtn);
  append(screen, top, { fillW: true });
  append(screen, divider(), { fillW: true });

  const body = autoFrame('Body Content', { dir: 'VERTICAL', p: 16, gap: 12 });

  // Hero Welcome Banner
  const hero = card('Welcome Banner', { p: 14, gap: 6, bg: DS.surface, stroke: DS.outline });
  const hRow = autoFrame('Top Row', { dir: 'HORIZONTAL', align: 'CENTER', justify: 'SPACE_BETWEEN' });
  addTxt(hRow, 'Trung tâm Quản trị UniTrade', 11.5, DS.primary, 'Bold');
  append(hRow, badge('Hôm nay', DS.primarySoft, DS.primaryDark, null, 6, 8, 3, 10));
  append(hero, hRow, { fillW: true });
  addTxt(hero, 'Chào buổi chiều, Admin', 17, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(hero, '● Hệ thống đang hoạt động ổn định · 99.98% Uptime · Room DB Đồng bộ', 11.5, DS.textSecondary, 'Medium', { fillW: true });
  append(body, hero, { fillW: true });

  // 2x2 KPI Bento Grid
  function kpiTile(label, value, tag, subAction, accentHex, tagBg, tagHex) {
    const t = card(`KPI: ${label}`, { p: 12, gap: 6 });
    const tr = autoFrame('KPI Top', { dir: 'HORIZONTAL', align: 'CENTER', justify: 'SPACE_BETWEEN' });
    addTxt(tr, label, 11, DS.textSecondary, 'Bold');
    append(tr, badge(tag, tagBg, tagHex, null, 6, 6, 2, 9.5));
    append(t, tr, { fillW: true });
    addTxt(t, value, 22, accentHex, 'Bold');
    addTxt(t, subAction, 11, DS.primary, 'Bold');
    return t;
  }

  const row1 = autoFrame('KPI Row 1', { dir: 'HORIZONTAL', gap: 10 });
  append(row1, kpiTile('Tổng sinh viên', '48', '2 xác minh', 'Quản lý hồ sơ ›', DS.textPrimary, DS.warningBg, DS.warningAmber), { fillW: true, grow: 1 });
  append(row1, kpiTile('Bài đăng hiện hữu', '19', '100% chuẩn', 'Khuôn viên hoạt động ›', DS.primary, DS.primarySoft, DS.primaryDark), { fillW: true, grow: 1 });
  append(body, row1, { fillW: true });

  const row2 = autoFrame('KPI Row 2', { dir: 'HORIZONTAL', gap: 10 });
  append(row2, kpiTile('Chờ duyệt tin & combo', '9', '3 AI cờ', 'Xử lý ngay ›', DS.warningAmber, DS.warningBg, DS.warning), { fillW: true, grow: 1 });
  append(row2, kpiTile('Báo cáo vi phạm', '2', 'Cần xử lý', 'Xem khiếu nại ›', DS.error, DS.errorBg, DS.errorDark), { fillW: true, grow: 1 });
  append(body, row2, { fillW: true });

  // Activity Chart Card
  const chartCard = card('Chart Card', { p: 14, gap: 10 });
  const cHead = autoFrame('Chart Header', { dir: 'HORIZONTAL', align: 'CENTER', justify: 'SPACE_BETWEEN' });
  const cLeft = autoFrame('Chart Titles', { dir: 'VERTICAL', gap: 2 });
  addTxt(cLeft, 'Hoạt động sàn UniTrade', 14, DS.textPrimary, 'Bold');
  addTxt(cLeft, 'Phân bổ tin đăng & giao dịch từ Room DB', 11, DS.textSecondary, 'Regular');
  append(cHead, cLeft, { fillW: true, grow: 1 });
  const seg = autoFrame('Week Month Toggle', { dir: 'HORIZONTAL', p: 3, gap: 4, r: 8, fills: solid(DS.surfaceVar) });
  append(seg, badge('Tuần', DS.primary, DS.white, null, 6, 10, 4, 10.5));
  append(seg, badge('Tháng', DS.surface, DS.textSecondary, null, 6, 10, 4, 10.5));
  append(cHead, seg);
  append(chartCard, cHead, { fillW: true });

  const metaRow = autoFrame('Chart Meta', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN' });
  addTxt(metaRow, '● Dữ liệu thực Room DB', 10.5, DS.primary, 'Bold');
  addTxt(metaRow, 'Đỉnh: T6 (6 hoạt động)', 10.5, DS.textPrimary, 'Bold');
  append(chartCard, metaRow, { fillW: true });

  const barsRow = autoFrame('Bars', {
    dir: 'HORIZONTAL', crossSize: 'FIXED', h: 96, pt: 8, gap: 10, align: 'MAX', justify: 'SPACE_BETWEEN',
  });
  const barVals = [['T2', 2, 28, false], ['T3', 3, 42, false], ['T4', 4, 54, false], ['T5', 3, 42, false], ['T6', 6, 76, true], ['T7', 5, 64, false], ['CN', 4, 52, false]];
  for (const [day, count, bh, peak] of barVals) {
    const col = autoFrame(`Bar ${day}`, { dir: 'VERTICAL', gap: 4, align: 'CENTER', justify: 'MAX' });
    addTxt(col, String(count), 10, peak ? DS.primary : DS.slate, peak ? 'Bold' : 'Medium');
    append(col, rectBox('Bar', 20, bh, peak ? DS.primary : DS.indigoBar, 6));
    addTxt(col, day, 11, peak ? DS.primary : DS.textSecondary, peak ? 'Bold' : 'Regular');
    append(barsRow, col, { fillW: true, grow: 1 });
  }
  append(chartCard, barsRow, { fillW: true });
  append(body, chartCard, { fillW: true });

  // Eco-Campus Banner
  const eco = card('Eco-Campus Impact', { p: 14, gap: 8, bg: DS.primary, stroke: DS.primaryDark });
  const eHead = autoFrame('Eco Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  addTxt(eHead, 'Tác động Xanh Eco-Campus', 14, DS.white, 'Bold');
  append(eHead, badge('Tích lũy', DS.primaryDark, DS.primaryContainer, null, 6, 8, 3, 10));
  append(eco, eHead, { fillW: true });

  const ecoMetrics = autoFrame('Eco Metrics', { dir: 'HORIZONTAL', gap: 10 });
  const m1 = autoFrame('CO2 Box', { dir: 'VERTICAL', p: 10, gap: 2, r: 10, fills: solid(DS.primaryDark) });
  addTxt(m1, '84.5 kg CO₂', 16, DS.white, 'Bold');
  addTxt(m1, 'Khí thải cắt giảm nhờ tái sử dụng', 10.5, DS.primaryContainer, 'Regular', { fillW: true });
  append(ecoMetrics, m1, { fillW: true, grow: 1 });

  const m2 = autoFrame('Items Box', { dir: 'VERTICAL', p: 10, gap: 2, r: 10, fills: solid(DS.primaryDark) });
  addTxt(m2, '52 món đồ', 16, DS.white, 'Bold');
  addTxt(m2, 'Giáo trình & đồ dùng đã trao tay', 10.5, DS.primaryContainer, 'Regular', { fillW: true });
  append(ecoMetrics, m2, { fillW: true, grow: 1 });
  append(eco, ecoMetrics, { fillW: true });
  append(body, eco, { fillW: true });

  // Risk & Moderation Alerts Preview
  const alertHdr = autoFrame('Alerts Header', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  addTxt(alertHdr, 'Cảnh báo & Hàng chờ duyệt', 13.5, DS.textPrimary, 'Bold');
  addTxt(alertHdr, 'Quản lý tất cả ›', 11.5, DS.primary, 'Bold');
  append(body, alertHdr, { fillW: true });

  const redAlert = card('Alert Reported', { p: 12, gap: 6, bg: DS.errorBg, stroke: DS.errorBorder, r: 12 });
  addTxt(redAlert, '[!] Báo cáo vi phạm: Đề thi Giải tích 1 kèm tài liệu', 13, DS.errorDark, 'Bold', { fillW: true });
  addTxt(redAlert, 'Lý do (2 lượt): Tài liệu cấm học vụ • Nguyễn Minh Tuấn', 11.5, DS.error, 'Regular', { fillW: true });
  const arRow = autoFrame('Alert Actions', { dir: 'HORIZONTAL', gap: 6, justify: 'MAX' });
  append(arRow, btn('Chi tiết', DS.surface, DS.textPrimary, DS.outline, 32, 8, 11));
  append(arRow, btn('Bỏ qua', DS.surface, DS.textPrimary, DS.outline, 32, 8, 11));
  append(arRow, btn('Gỡ tin', DS.error, DS.white, null, 32, 8, 11));
  append(redAlert, arRow, { fillW: true });
  append(body, redAlert, { fillW: true });

  append(screen, body, { fillW: true });
  append(screen, adminBottomNav(0), { fillW: true });
  return screen;
}

// ============================================================================
// BUILDER 2a: Admin Listing Moderation (Tab 2a)
// ============================================================================
function buildScreen2a_ListingModeration() {
  const screen = phoneScreen('2a. UniTrade Admin - Kiểm duyệt Bài đăng (Tab 2a)');
  append(screen, adminHeader('Kiểm duyệt tin đăng', 'ADMIN PORTAL • AI Auto-Moderation'), { fillW: true });

  // Segmented Tabs
  const segWrap = autoFrame('Segmented Wrap', { dir: 'VERTICAL', px: 16, pb: 10, fills: solid(DS.surface) });
  const seg = autoFrame('Segmented Switcher', { dir: 'HORIZONTAL', crossSize: 'FIXED', h: 44, p: 3, gap: 4, r: 10, fills: solid(DS.surfaceVar) });

  const tPost = autoFrame('Tab Bài đăng', { dir: 'HORIZONTAL', gap: 5, r: 8, fills: solid(DS.surface), shadow: true, align: 'CENTER', justify: 'CENTER' });
  addTxt(tPost, 'Bài đăng', 12.5, DS.textPrimary, 'Bold');
  append(tPost, badge('9', DS.primary, DS.white, null, 6, 6, 2, 10));
  append(seg, tPost, { fillW: true, grow: 1.15, fillH: true });

  const tCombo = autoFrame('Tab Combo', { dir: 'HORIZONTAL', gap: 5, r: 8, align: 'CENTER', justify: 'CENTER' });
  addTxt(tCombo, 'Combo', 12.5, DS.slate, 'Bold');
  append(tCombo, badge('2', '#E2E8F0', '#475569', null, 6, 6, 2, 10));
  append(seg, tCombo, { fillW: true, grow: 1, fillH: true });

  const tDemand = autoFrame('Tab Nhu cầu', { dir: 'HORIZONTAL', gap: 5, r: 8, align: 'CENTER', justify: 'CENTER' });
  addTxt(tDemand, 'Nhu cầu', 12.5, DS.slate, 'Bold');
  append(tDemand, badge('3', '#E2E8F0', '#475569', null, 6, 6, 2, 10));
  append(seg, tDemand, { fillW: true, grow: 1, fillH: true });

  append(segWrap, seg, { fillW: true });
  append(screen, segWrap, { fillW: true });

  // 4-Column Stats Row
  const stats = autoFrame('Stats Summary', { dir: 'HORIZONTAL', px: 14, pb: 10, gap: 6, fills: solid(DS.surface) });
  const sItems = [['CHỜ DUYỆT', '5', '#D97706'], ['AI GẮN CỜ', '3', DS.warningAmber], ['BỊ TỐ CÁO', '2', DS.error], ['ĐÃ GỠ / SỬA', '1', DS.textPrimary]];
  for (const [k, v, c] of sItems) {
    const box = autoFrame(`Stat ${k}`, { dir: 'VERTICAL', p: 8, gap: 2, r: 10, fills: solid(DS.surfaceVar), align: 'CENTER' });
    addTxt(box, k, 9.5, DS.textSecondary, 'Bold');
    addTxt(box, v, 17, c, 'Bold');
    append(stats, box, { fillW: true, grow: 1 });
  }
  append(screen, stats, { fillW: true });

  // Search + Filter Chips
  const toolbar = autoFrame('Toolbar', { dir: 'VERTICAL', px: 16, pb: 10, gap: 8, fills: solid(DS.surface) });
  append(toolbar, searchBar('Tìm theo tên bài đăng hoặc sinh viên...'), { fillW: true });
  append(toolbar, chipRow([['Chờ duyệt mới (5)', true], ['AI gắn cờ (3)', false], ['Bị tố cáo (2)', false], ['Đã gỡ / Cần sửa (1)', false]]), { fillW: true });
  append(screen, toolbar, { fillW: true });
  append(screen, divider(), { fillW: true });

  // Queue Feed
  const feed = autoFrame('Moderation Queue', { dir: 'VERTICAL', p: 16, gap: 12 });

  // Card 1 (AI Flagged)
  const c1 = card('Listing Card (AI Flagged)', { p: 14, gap: 10 });
  const c1Top = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  append(c1Top, badge('AI GẮN CỜ • TỪ KHÓA CẤM', DS.warningBg, DS.warningAmber, DS.warningBorder, 8));
  addTxt(c1Top, '5 phút trước', 11, DS.textTertiary, 'Regular');
  append(c1, c1Top, { fillW: true });

  const c1Body = autoFrame('Item Info', { dir: 'HORIZONTAL', gap: 12, align: 'CENTER' });
  const thumb1 = autoFrame('Thumb', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 68, h: 68, r: 10, fills: solid(DS.surfaceVar), stroke: DS.outline, align: 'CENTER', justify: 'CENTER' });
  addTxt(thumb1, 'ẢNH', 11, DS.primary, 'Bold');
  append(c1Body, thumb1);
  const col1 = autoFrame('Meta', { dir: 'VERTICAL', gap: 3 });
  addTxt(col1, 'Bán bộ đề thi Giải tích 1 & phao thi photo', 14.5, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(col1, '50.000đ • Sách & Giáo trình', 12.5, DS.primary, 'Bold', { fillW: true });
  addTxt(col1, 'Trần Văn Minh (ĐH Bách khoa) • Cổng A', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(c1Body, col1, { fillW: true, grow: 1 });
  append(c1, c1Body, { fillW: true });

  const aiWarn = autoFrame('AI Note', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.warningBg), stroke: DS.warningBorder });
  addTxt(aiWarn, 'AI: Phát hiện từ khóa nhạy cảm ("đề thi", "phao thi") cần Admin xác minh.', 12, DS.warning, 'Bold', { fillW: true });
  append(c1, aiWarn, { fillW: true });

  const c1Act = autoFrame('Actions', { dir: 'HORIZONTAL', gap: 8 });
  append(c1Act, btn('Chi tiết', DS.surface, DS.textPrimary, DS.outline, 38, 10, 12), { fillW: true, grow: 0.9 });
  append(c1Act, btn('Cần sửa', DS.surface, DS.warningAmber, DS.warningBorder, 38, 10, 12), { fillW: true, grow: 1 });
  append(c1Act, btn('Duyệt lên sàn', DS.primary, DS.white, null, 38, 10, 12), { fillW: true, grow: 1.2 });
  append(c1, c1Act, { fillW: true });
  append(feed, c1, { fillW: true });

  // Card 2 (Clean Pending)
  const c2 = card('Listing Card (Clean)', { p: 14, gap: 10 });
  const c2Top = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  append(c2Top, badge('CHỜ DUYỆT MỚI', DS.primarySoft, DS.primaryDark, null, 8));
  addTxt(c2Top, '14 phút trước', 11, DS.textTertiary, 'Regular');
  append(c2, c2Top, { fillW: true });
  const c2Body = autoFrame('Item Info', { dir: 'HORIZONTAL', gap: 12, align: 'CENTER' });
  const thumb2 = autoFrame('Thumb', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 68, h: 68, r: 10, fills: solid(DS.surfaceVar), stroke: DS.outline, align: 'CENTER', justify: 'CENTER' });
  addTxt(thumb2, 'ẢNH', 11, DS.primary, 'Bold');
  append(c2Body, thumb2);
  const col2 = autoFrame('Meta', { dir: 'VERTICAL', gap: 3 });
  addTxt(col2, 'Bình giữ nhiệt Lock&Lock 500ml còn mới 95%', 14.5, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(col2, '120.000đ • Đồ dùng KTX', 12.5, DS.primary, 'Bold', { fillW: true });
  addTxt(col2, 'Lê Minh Anh (ĐH Sư phạm Kỹ thuật)', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(c2Body, col2, { fillW: true, grow: 1 });
  append(c2, c2Body, { fillW: true });
  const aiOk = autoFrame('AI Ok', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.primarySoft) });
  addTxt(aiOk, 'AI Auto-Moderation: Nội dung hợp lệ, không phát hiện từ khóa vi phạm.', 12, DS.primaryDark, 'Medium', { fillW: true });
  append(c2, aiOk, { fillW: true });
  append(feed, c2, { fillW: true });

  append(screen, feed, { fillW: true });
  append(screen, adminBottomNav(1), { fillW: true });
  return screen;
}

// ============================================================================
// BUILDER 2b: Admin Combo & Demand Moderation (Tab 2b)
// ============================================================================
function buildScreen2b_ComboAndDemands() {
  const screen = phoneScreen('2b. UniTrade Admin - Kiểm duyệt Combo & Nhu cầu (Tab 2b)');
  append(screen, adminHeader('UniTrade Admin', 'ADMIN PORTAL • Combo & Nhu cầu', 'Về Sinh viên', '2'), { fillW: true });

  // Segmented Tabs (Combo selected)
  const segWrap = autoFrame('Segmented Wrap', { dir: 'VERTICAL', px: 16, pb: 10, fills: solid(DS.surface) });
  const seg = autoFrame('Segmented', { dir: 'HORIZONTAL', crossSize: 'FIXED', h: 44, p: 3, gap: 4, r: 10, fills: solid(DS.surfaceVar) });

  const tPost = autoFrame('Tab Bài đăng', { dir: 'HORIZONTAL', gap: 5, r: 8, align: 'CENTER', justify: 'CENTER' });
  addTxt(tPost, 'Bài đăng', 12.5, DS.slate, 'Bold');
  append(tPost, badge('5', '#E2E8F0', '#475569', null, 6, 6, 2, 10));
  append(seg, tPost, { fillW: true, grow: 1, fillH: true });

  const tCombo = autoFrame('Tab Combo', { dir: 'HORIZONTAL', gap: 5, r: 8, fills: solid(DS.surface), shadow: true, align: 'CENTER', justify: 'CENTER' });
  addTxt(tCombo, 'Combo', 12.5, DS.textPrimary, 'Bold');
  append(tCombo, badge('2', DS.primary, DS.white, null, 6, 6, 2, 10));
  append(seg, tCombo, { fillW: true, grow: 1.2, fillH: true });

  const tDemand = autoFrame('Tab Nhu cầu', { dir: 'HORIZONTAL', gap: 5, r: 8, align: 'CENTER', justify: 'CENTER' });
  addTxt(tDemand, 'Nhu cầu', 12.5, DS.slate, 'Bold');
  append(tDemand, badge('3', '#E2E8F0', '#475569', null, 6, 6, 2, 10));
  append(seg, tDemand, { fillW: true, grow: 1, fillH: true });
  append(segWrap, seg, { fillW: true });

  append(segWrap, chipRow([['Chờ duyệt', true], ['AI đã gắn cờ (5)', false], ['Đã xử lý hôm nay', false]]), { fillW: true });
  const subBan = autoFrame('Sub Banner', { dir: 'HORIZONTAL', pt: 4, justify: 'SPACE_BETWEEN', align: 'CENTER' });
  addTxt(subBan, '● 2 combo đang chờ duyệt', 12, DS.textSecondary, 'Bold');
  addTxt(subBan, 'Tự động quét AI 100%', 11, DS.primary, 'Bold');
  append(segWrap, subBan, { fillW: true });
  append(screen, segWrap, { fillW: true });
  append(screen, divider(), { fillW: true });

  const body = autoFrame('Body', { dir: 'VERTICAL', p: 16, gap: 14 });

  // Combo Card
  const cc = card('Admin Combo Card', { p: 14, gap: 10 });
  const sellerRow = autoFrame('Seller', { dir: 'HORIZONTAL', gap: 10, align: 'CENTER' });
  const av = autoFrame('Av', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 34, h: 34, r: 10, fills: solid(DS.primarySoft), align: 'CENTER', justify: 'CENTER' });
  addTxt(av, 'H', 13, DS.primaryDark, 'Bold');
  append(sellerRow, av);
  const sMeta = autoFrame('Meta', { dir: 'VERTICAL', gap: 1 });
  addTxt(sMeta, 'Trần Quốc Huy', 13.5, DS.textPrimary, 'Bold');
  addTxt(sMeta, 'ĐH Bách khoa • KTX Khu A', 11, DS.textSecondary, 'Regular');
  append(sellerRow, sMeta, { fillW: true, grow: 1 });
  append(sellerRow, badge('AI gắn cờ', DS.warningBg, DS.warningAmber, DS.warningBorder, 8));
  append(cc, sellerRow, { fillW: true });

  const comboPreview = autoFrame('Combo Preview', { dir: 'HORIZONTAL', gap: 12, align: 'CENTER' });
  const cThumb = autoFrame('Combo Thumb', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 72, h: 72, r: 10, fills: solid(DS.surfaceVar), stroke: DS.outline, align: 'CENTER', justify: 'CENTER' });
  addTxt(cThumb, 'COMBO', 11, DS.primary, 'Bold');
  append(comboPreview, cThumb);
  const cInfo = autoFrame('Combo Info', { dir: 'VERTICAL', gap: 4 });
  addTxt(cInfo, 'Combo phòng trọ KTX (4 món)', 14.5, DS.textPrimary, 'Bold', { fillW: true });
  const priceRow = autoFrame('Price Row', { dir: 'HORIZONTAL', gap: 8, align: 'CENTER' });
  addTxt(priceRow, '180.000đ', 14.5, DS.primary, 'Bold');
  addTxt(priceRow, '250.000đ', 12, DS.textTertiary, 'Regular', { strike: true });
  append(priceRow, badge('Tiết kiệm 28%', DS.primarySoft, DS.primaryDark, null, 6, 6, 2, 10));
  append(cInfo, priceRow);
  addTxt(cInfo, '• Giáo trình, Đèn LED, Bàn gấp, Ấm siêu tốc', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(comboPreview, cInfo, { fillW: true, grow: 1 });
  append(cc, comboPreview, { fillW: true });

  addTxt(cc, 'Kiểm tra chi tiết từng món ▸', 12, DS.primary, 'Bold');
  const comboActs = autoFrame('Combo Actions', { dir: 'HORIZONTAL', gap: 8 });
  append(comboActs, btn('Yêu cầu sửa', DS.surface, DS.warningAmber, DS.warningBorder, 38, 10, 12), { fillW: true, grow: 1 });
  append(comboActs, btn('Duyệt combo', DS.primary, DS.white, null, 38, 10, 12), { fillW: true, grow: 1.2 });
  append(cc, comboActs, { fillW: true });
  append(body, cc, { fillW: true });

  // Demand Card Preview
  addTxt(body, 'MẪU THẺ TAB NHU CẦU (TÌM MUA)', 11, DS.textTertiary, 'Bold', { fillW: true });
  const dc = card('Admin Demand Card', { p: 14, gap: 8 });
  const dTop = autoFrame('Demand Header', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  addTxt(dTop, 'Phạm Hoàng Đạt • ĐH Bách khoa', 13, DS.textPrimary, 'Bold');
  append(dTop, badge('AI gắn cờ', DS.warningBg, DS.warningAmber, DS.warningBorder, 8));
  append(dc, dTop, { fillW: true });
  addTxt(dc, 'Cần mua đề thi năm ngoái môn Giải tích 1', 14, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(dc, 'Ngân sách: Tối đa 150.000đ • Công khai', 12, DS.primary, 'Bold', { fillW: true });
  const dActs = autoFrame('Demand Actions', { dir: 'HORIZONTAL', gap: 6 });
  append(dActs, btn('Giữ lại', DS.primary, DS.white, null, 36, 8, 11.5), { fillW: true, grow: 1 });
  append(dActs, btn('Ẩn nhu cầu', DS.surface, DS.textPrimary, DS.outline, 36, 8, 11.5), { fillW: true, grow: 1 });
  append(dActs, btn('Cảnh cáo', DS.error, DS.white, null, 36, 8, 11.5), { fillW: true, grow: 1 });
  append(dc, dActs, { fillW: true });
  append(body, dc, { fillW: true });

  append(screen, body, { fillW: true });
  append(screen, adminBottomNav(1), { fillW: true });
  return screen;
}

// ============================================================================
// BUILDER 3: Admin Moderation Detail
// ============================================================================
function buildScreen3_ModerationDetail() {
  const screen = phoneScreen('3. UniTrade Admin - Chi tiết Kiểm duyệt');
  append(screen, adminHeader('Chi tiết kiểm duyệt', 'ADMIN PORTAL • #post_179712', 'Xem như SV'), { fillW: true });
  append(screen, divider(), { fillW: true });

  const body = autoFrame('Detail Body', { dir: 'VERTICAL', p: 16, gap: 12 });

  // Product Overview Card
  const cInfo = card('Product Info Card', { p: 14, gap: 10 });
  const badgeRow = autoFrame('Type & Status', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  append(badgeRow, badge('Tin lẻ • Sách & Giáo trình', DS.infoBg, DS.info, null, 8));
  append(badgeRow, badge('CHỜ DUYỆT', DS.warningBg, DS.warningAmber, DS.warningBorder, 8));
  append(cInfo, badgeRow, { fillW: true });

  const gallery = autoFrame('Gallery Strip', { dir: 'HORIZONTAL', gap: 8 });
  for (let i = 1; i <= 3; i++) {
    const ph = autoFrame(`Photo ${i}`, {
      dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED',
      w: 108, h: 86, r: 10, fills: solid(DS.surfaceVar), stroke: DS.outline, align: 'CENTER', justify: 'CENTER',
    });
    addTxt(ph, `Ảnh ${i}`, 11, DS.primary, 'Bold');
    append(gallery, ph);
  }
  append(cInfo, gallery, { fillW: true });

  addTxt(cInfo, 'Giáo trình Giải tích 1 & 2 - ĐH Bách khoa (Mới 95%)', 16, DS.textPrimary, 'Bold', { fillW: true });
  const pRow = autoFrame('Prices', { dir: 'HORIZONTAL', gap: 8, align: 'CENTER' });
  addTxt(pRow, '45.000đ', 18, DS.primary, 'Bold');
  addTxt(pRow, '85.000đ', 13, DS.textTertiary, 'Regular', { strike: true });
  append(cInfo, pRow);
  addTxt(cInfo, 'Tình trạng: Mới 95% • Khu vực: Cổng chính ĐH Bách khoa', 12, DS.textSecondary, 'Medium', { fillW: true });
  addTxt(cInfo, 'Điểm hẹn: Cổng A, Thư viện • Khung giờ: 11:30 - 17:30', 12, DS.textSecondary, 'Regular', { fillW: true });

  const descBox = autoFrame('Desc Box', { dir: 'VERTICAL', p: 10, gap: 4, r: 10, fills: solid(DS.surfaceSlate), stroke: DS.outlineSlate });
  addTxt(descBox, 'MÔ TẢ CHI TIẾT BÀI ĐĂNG', 10.5, DS.textTertiary, 'Bold');
  addTxt(descBox, 'Sách in rõ đẹp, không rách trang, kèm toàn bộ ghi chú giải bài tập ôn thi cuối kỳ kỳ 1.', 12.5, DS.textPrimary, 'Regular', { fillW: true });
  append(cInfo, descBox, { fillW: true });
  append(body, cInfo, { fillW: true });

  // AI Moderation Box
  const aiCard = card('AI Auto-Moderation Card', { p: 14, gap: 8 });
  addTxt(aiCard, 'ĐÁNH GIÁ TỰ ĐỘNG (AI MODERATION)', 11, DS.textTertiary, 'Bold', { fillW: true });
  const aiBox = autoFrame('AI Verdict Box', { dir: 'VERTICAL', p: 10, r: 10, fills: solid(DS.primarySoft) });
  addTxt(aiBox, '✓ AI kiểm tra tự động: Nội dung hợp lệ, không phát hiện từ khóa vi phạm hay giá bất thường.', 12, DS.primaryDark, 'Medium', { fillW: true });
  append(aiCard, aiBox, { fillW: true });
  append(body, aiCard, { fillW: true });

  // Reports & Appeals Card
  const repCard = card('Reports & Appeals Card', { p: 14, gap: 8 });
  addTxt(repCard, 'BÁO CÁO VI PHẠM & KHIẾU NẠI LIÊN QUAN', 11, DS.textTertiary, 'Bold', { fillW: true });
  addTxt(repCard, '• Chưa ghi nhận tố cáo hoặc kháng nghị cho bài đăng này.', 12, DS.textSecondary, 'Regular', { fillW: true });
  append(body, repCard, { fillW: true });

  // Seller Card
  const sellerCard = card('Seller Card', { p: 14, gap: 10 });
  const sTop = autoFrame('Seller Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  addTxt(sTop, 'SINH VIÊN ĐĂNG BÀI', 11, DS.textTertiary, 'Bold');
  addTxt(sTop, 'Quản lý SV ›', 11.5, DS.primary, 'Bold');
  append(sellerCard, sTop, { fillW: true });
  const sRow = autoFrame('Seller Info', { dir: 'HORIZONTAL', gap: 10, align: 'CENTER' });
  const sav = autoFrame('Av', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 38, h: 38, r: 10, fills: solid(DS.primarySoft), align: 'CENTER', justify: 'CENTER' });
  addTxt(sav, 'LH', 13, DS.primaryDark, 'Bold');
  append(sRow, sav);
  const sTxt = autoFrame('Meta', { dir: 'VERTICAL', gap: 2 });
  addTxt(sTxt, 'Lê Văn Hải • MSSV: 2415053122316', 13, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(sTxt, 'ĐH Sư phạm Kỹ thuật • Đã xác minh • 4.9★', 11.5, DS.primary, 'Medium', { fillW: true });
  append(sRow, sTxt, { fillW: true, grow: 1 });
  append(sellerCard, sRow, { fillW: true });
  append(body, sellerCard, { fillW: true });

  append(screen, body, { fillW: true });

  // Sticky Bottom Moderation Action Bar
  const sticky = autoFrame('Sticky Bottom Moderation Bar', {
    dir: 'HORIZONTAL', p: 12, gap: 8, fills: solid(DS.surface), stroke: DS.outline, align: 'CENTER',
  });
  append(sticky, btn('Gỡ tin', DS.error, DS.white, null, 42, 10, 12.5), { fillW: true, grow: 0.9 });
  append(sticky, btn('Cần sửa', DS.surface, DS.warningAmber, DS.warningBorder, 42, 10, 12.5), { fillW: true, grow: 1 });
  append(sticky, btn('Duyệt lên sàn', DS.primary, DS.white, null, 42, 10, 12.5), { fillW: true, grow: 1.3 });
  append(screen, sticky, { fillW: true });

  return screen;
}

// ============================================================================
// BUILDER 4: Admin Student Approval & Reputation (Tab 3)
// ============================================================================
function buildScreen4_StudentManagement() {
  const screen = phoneScreen('4. UniTrade Admin - Quản lý Sinh viên & Duyệt thẻ (Tab 3)');
  append(screen, adminHeader('Quản lý sinh viên', 'ADMIN PORTAL • Duyệt thẻ & Uy tín', 'Về Sinh viên', '≡'), { fillW: true });

  const toolbar = autoFrame('Toolbar', { dir: 'VERTICAL', px: 16, pb: 10, gap: 8, fills: solid(DS.surface) });
  append(toolbar, searchBar('Tìm tên sinh viên, MSSV, trường hoặc khoa...'), { fillW: true });

  // SSO Sync Bar
  const sso = autoFrame('SSO Sync Pill', {
    dir: 'HORIZONTAL', px: 12, py: 8, gap: 8, r: 10, fills: solid(DS.primarySoft), align: 'CENTER',
  });
  addTxt(sso, '●', 10, DS.primary, 'Bold');
  addTxt(sso, 'Đồng bộ SSO Campus • 46/48 sinh viên đã xác minh', 11, DS.primaryDark, 'Bold', { fillW: true, grow: 1 });
  append(sso, badge('2 chờ duyệt', DS.warningBg, DS.warningAmber, DS.warningBorder, 6, 8, 3, 10));
  append(toolbar, sso, { fillW: true });

  append(toolbar, chipRow([['Chờ duyệt thẻ (2)', true], ['Tất cả SV (48)', false], ['Đã xác minh (45)', false], ['Cảnh cáo / Từ chối (1)', false]]), { fillW: true });
  append(screen, toolbar, { fillW: true });
  append(screen, divider(), { fillW: true });

  const feed = autoFrame('Student Feed', { dir: 'VERTICAL', p: 16, gap: 12 });

  // Priority Student Verification Card
  const sc1 = card('Priority Verification Card', { p: 14, gap: 10 });
  const sc1Top = autoFrame('Header', { dir: 'HORIZONTAL', gap: 10, align: 'CENTER' });
  const av1 = autoFrame('Av', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 40, h: 40, r: 10, fills: solid(DS.warningBg), stroke: DS.warningBorder, align: 'CENTER', justify: 'CENTER' });
  addTxt(av1, 'MT', 13, DS.warningAmber, 'Bold');
  append(sc1Top, av1);
  const st1 = autoFrame('Info', { dir: 'VERTICAL', gap: 2 });
  addTxt(st1, 'Nguyễn Minh Tuấn • MSSV: 2415053122301', 13.5, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(st1, 'Khoa Công nghệ Số • ĐH Sư phạm Kỹ thuật', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(sc1Top, st1, { fillW: true, grow: 1 });
  append(sc1Top, badge('CHỜ DUYỆT', DS.warningBg, DS.warningAmber, DS.warningBorder, 8));
  append(sc1, sc1Top, { fillW: true });

  // Student ID Preview Box
  const idPreview = autoFrame('Student ID Card Preview', {
    dir: 'VERTICAL', p: 12, gap: 6, r: 10, fills: solid(DS.surfaceVar), stroke: DS.outline,
  });
  addTxt(idPreview, 'ẢNH THẺ SINH VIÊN ĐÃ TẢI LÊN (MẶT TRƯỚC)', 10, DS.textTertiary, 'Bold');
  const idBox = autoFrame('ID Image Frame', {
    dir: 'HORIZONTAL', crossSize: 'FIXED', h: 92, r: 8, fills: solid(DS.white), stroke: DS.outline, align: 'CENTER', justify: 'CENTER',
  });
  addTxt(idBox, 'Thẻ SV: 2415053122301 • Hợp lệ (Khớp SSO Trường)', 12, DS.primary, 'Bold');
  append(idPreview, idBox, { fillW: true });
  append(sc1, idPreview, { fillW: true });

  const sActs1 = autoFrame('Actions', { dir: 'HORIZONTAL', gap: 8 });
  append(sActs1, btn('Từ chối thẻ', DS.surface, DS.error, DS.errorBorder, 38, 10, 12), { fillW: true, grow: 1 });
  append(sActs1, btn('Phê duyệt xác minh', DS.primary, DS.white, null, 38, 10, 12), { fillW: true, grow: 1.4 });
  append(sc1, sActs1, { fillW: true });
  append(feed, sc1, { fillW: true });

  // Verified Reputable Student Card
  const sc2 = card('Verified Student Card', { p: 14, gap: 8 });
  const sc2Top = autoFrame('Header', { dir: 'HORIZONTAL', gap: 10, align: 'CENTER' });
  const av2 = autoFrame('Av', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 40, h: 40, r: 10, fills: solid(DS.primarySoft), align: 'CENTER', justify: 'CENTER' });
  addTxt(av2, 'LH', 13, DS.primaryDark, 'Bold');
  append(sc2Top, av2);
  const st2 = autoFrame('Info', { dir: 'VERTICAL', gap: 2 });
  addTxt(st2, 'Lê Văn Hải • MSSV: 2415053122316', 13.5, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(st2, 'CNTT • ĐH Sư phạm Kỹ thuật • Uy tín 4.9★ (8 giao dịch)', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(sc2Top, st2, { fillW: true, grow: 1 });
  append(sc2Top, badge('ĐÃ XÁC MINH', DS.primarySoft, DS.primaryDark, null, 8));
  append(sc2, sc2Top, { fillW: true });
  append(feed, sc2, { fillW: true });

  append(screen, feed, { fillW: true });
  append(screen, adminBottomNav(2), { fillW: true });
  return screen;
}

// ============================================================================
// BUILDER 5: Admin Reports & Appeals Hub (Tab 4)
// ============================================================================
function buildScreen5_ReportsAndAppeals() {
  const screen = phoneScreen('5. UniTrade Admin - Báo cáo & Khiếu nại (Tab 4)');
  append(screen, adminHeader('Báo cáo & Khiếu nại', 'ADMIN PORTAL • Trung tâm xử lý vi phạm'), { fillW: true });

  // 3 KPI Boxes
  const kpis = autoFrame('3 KPI Row', { dir: 'HORIZONTAL', px: 16, pb: 10, gap: 6, fills: solid(DS.surface) });
  for (const [k, v, c] of [['TỐ CÁO MỞ', '2', DS.error], ['KHIẾU NẠI MỞ', '1', DS.warning], ['ĐÃ XỬ LÝ', '4', DS.primary]]) {
    const b = autoFrame(`KPI ${k}`, { dir: 'VERTICAL', py: 9, px: 6, gap: 2, r: 10, fills: solid(DS.surfaceVar), align: 'CENTER' });
    addTxt(b, k, 10, DS.textSecondary, 'Bold');
    addTxt(b, v, 18, c, 'Bold');
    append(kpis, b, { fillW: true, grow: 1 });
  }
  append(screen, kpis, { fillW: true });

  // Search + 4 Chips
  const toolbar = autoFrame('Toolbar', { dir: 'VERTICAL', px: 16, pb: 8, gap: 8, fills: solid(DS.surface) });
  append(toolbar, searchBar('Tìm theo tên bài đăng, người bán hoặc lý do...'), { fillW: true });
  append(toolbar, chipRow([['Tố cáo mở (2)', true], ['Khiếu nại & Lỗi (1)', false], ['Đã xử lý (4)', false], ['Tất cả', false]]), { fillW: true });
  append(screen, toolbar, { fillW: true });
  append(screen, divider(), { fillW: true });

  const feed = autoFrame('Reports Feed', { dir: 'VERTICAL', p: 16, gap: 12 });
  addTxt(feed, 'TỐ CÁO VI PHẠM BÀI ĐĂNG (2)', 11, DS.textTertiary, 'Bold', { fillW: true });

  // Violation Report Card
  const rc1 = card('Report Card', { p: 14, gap: 10 });
  const rTop = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  append(rTop, badge('CHỜ XỬ LÝ • 2 báo cáo', DS.errorBg, DS.error, DS.errorBorder, 8));
  addTxt(rTop, '13/12 15:20', 11, DS.textTertiary, 'Regular');
  append(rc1, rTop, { fillW: true });

  const rBody = autoFrame('Body', { dir: 'HORIZONTAL', gap: 12, align: 'CENTER' });
  const rThumb = autoFrame('Thumb', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 58, h: 58, r: 10, fills: solid(DS.surfaceVar), stroke: DS.outline, align: 'CENTER', justify: 'CENTER' });
  addTxt(rThumb, 'TIN', 11, DS.primary, 'Bold');
  append(rBody, rThumb);
  const rCol = autoFrame('Col', { dir: 'VERTICAL', gap: 2 });
  addTxt(rCol, 'Tai nghe AirPods Rep 1:1 mới nguyên seal', 14.5, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(rCol, '190.000đ • Trạng thái tin: ACTIVE', 12, DS.primary, 'Bold', { fillW: true });
  addTxt(rCol, 'Người đăng: Hoàng Anh (102210155) • Tố cáo bởi: Minh Khoa', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(rBody, rCol, { fillW: true, grow: 1 });
  append(rc1, rBody, { fillW: true });

  const rReason = autoFrame('Reason Box', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.errorBg), stroke: DS.errorBorder });
  addTxt(rReason, 'Lý do tố cáo: Hàng giả / hàng nhái Rep 1:1 vi phạm quy chế sàn sinh viên.', 12, DS.error, 'Bold', { fillW: true });
  append(rc1, rReason, { fillW: true });

  const rActs = autoFrame('Actions', { dir: 'HORIZONTAL', gap: 8 });
  append(rActs, btn('Chi tiết', DS.surface, DS.textPrimary, DS.outline, 40, 10, 12), { fillW: true, grow: 0.9 });
  append(rActs, btn('Bỏ qua', DS.surface, DS.textPrimary, DS.outline, 40, 10, 12), { fillW: true, grow: 0.9 });
  append(rActs, btn('Gỡ & Cảnh báo', DS.error, DS.white, null, 40, 10, 12), { fillW: true, grow: 1.3 });
  append(rc1, rActs, { fillW: true });
  append(feed, rc1, { fillW: true });

  addTxt(feed, 'KHIẾU NẠI & BÁO LỖI SINH VIÊN (1)', 11, DS.textTertiary, 'Bold', { fillW: true });

  // Support Appeal Card
  const tc = card('Support Appeal Card', { p: 14, gap: 10 });
  const tTop = autoFrame('Top', { dir: 'HORIZONTAL', gap: 6, align: 'CENTER' });
  append(tTop, badge('KHÁNG NGHỊ THẺ SV', DS.infoBg, DS.info, null, 8));
  append(tTop, badge('CHỜ PHẢN HỒI', DS.errorBg, DS.error, DS.errorBorder, 8));
  addTxt(tTop, '13/12 14:40', 11, DS.textTertiary, 'Regular', { fillW: true, grow: 1, align: 'RIGHT' });
  append(tc, tTop, { fillW: true });
  addTxt(tc, 'Trần Thảo Vy • 2415053122398 • Khoa Kinh tế', 13.5, DS.textPrimary, 'Bold', { fillW: true });
  const tMsg = autoFrame('Msg', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.surfaceVar) });
  addTxt(tMsg, 'Em đã chụp lại ảnh thẻ sinh viên rõ nét hơn nhờ Admin xem xét mở khóa xác minh giúp em.', 12.5, DS.textSecondary, 'Regular', { fillW: true });
  append(tc, tMsg, { fillW: true });
  const tActs = autoFrame('Actions', { dir: 'HORIZONTAL', gap: 8 });
  append(tActs, btn('Hồ sơ Sinh viên', DS.surface, DS.textPrimary, DS.outline, 40, 10, 12), { fillW: true, grow: 1 });
  append(tActs, btn('Đánh dấu đã xử lý', DS.primary, DS.white, null, 40, 10, 12), { fillW: true, grow: 1.2 });
  append(tc, tActs, { fillW: true });
  append(feed, tc, { fillW: true });

  append(screen, feed, { fillW: true });
  append(screen, adminBottomNav(3), { fillW: true });
  return screen;
}

// ============================================================================
// BUILDER 6: Admin System Settings & Room DB (Tab 5)
// ============================================================================
function buildScreen6_SystemSettings() {
  const screen = phoneScreen('6. UniTrade Admin - Hệ thống Quản trị (Tab 5)');
  append(screen, adminHeader('Hệ thống Quản trị', 'ADMIN PORTAL • Cấu hình & Room DB'), { fillW: true });
  append(screen, divider(), { fillW: true });

  const body = autoFrame('System Body', { dir: 'VERTICAL', p: 16, gap: 12 });

  // 1. Admin Account Card
  const cAcc = card('Admin Account Card', { p: 16, gap: 12 });
  const accRow = autoFrame('Acc Info', { dir: 'HORIZONTAL', gap: 12, align: 'CENTER' });
  const shield = autoFrame('Shield', {
    dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED',
    w: 48, h: 48, r: 8, fills: solid(DS.primary), align: 'CENTER', justify: 'CENTER',
  });
  addTxt(shield, 'AD', 15, DS.white, 'Bold');
  append(accRow, shield);
  const accTxt = autoFrame('Txt', { dir: 'VERTICAL', gap: 2 });
  addTxt(accTxt, 'Ban Quản Trị UniTrade', 15.5, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(accTxt, 'admin@ute.udn.vn • ĐH Sư phạm Kỹ thuật', 12, DS.textSecondary, 'Regular', { fillW: true });
  append(accRow, accTxt, { fillW: true, grow: 1 });
  append(accRow, badge('ADMIN', DS.primarySoft, DS.primary, null, 8));
  append(cAcc, accRow, { fillW: true });
  append(cAcc, btn('Chuyển về tài khoản Sinh viên', DS.primary, DS.white, null, 42, 10, 13), { fillW: true });
  append(body, cAcc, { fillW: true });

  // 2. Moderation Policy Card
  const cPol = card('AI Moderation Policy Card', { p: 16, gap: 8 });
  addTxt(cPol, 'Chính sách AI Auto-Moderation', 14.5, DS.textPrimary, 'Bold');
  addTxt(cPol, 'Áp dụng trực tiếp khi Sinh viên đăng bài mới', 12, DS.textSecondary, 'Regular');

  function toggleRow(title, sub, on = true) {
    const row = autoFrame(`Toggle: ${title}`, {
      dir: 'HORIZONTAL', p: 12, gap: 10, r: 10, fills: solid(DS.surfaceVar), align: 'CENTER',
    });
    const col = autoFrame('Texts', { dir: 'VERTICAL', gap: 2 });
    addTxt(col, title, 13, DS.textPrimary, 'Bold', { fillW: true });
    addTxt(col, sub, 11.5, DS.textSecondary, 'Regular', { fillW: true });
    append(row, col, { fillW: true, grow: 1 });

    const sw = autoFrame('Switch', {
      dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED',
      w: 48, h: 28, px: 4, r: 14,
      fills: solid(on ? DS.primary : '#CBD5E1'),
      align: 'CENTER',
      justify: on ? 'MAX' : 'MIN',
    });
    const knob = figma.createEllipse();
    knob.resize(20, 20);
    knob.fills = solid(DS.white);
    sw.appendChild(knob);
    append(row, sw);
    return row;
  }

  append(cPol, toggleRow('Quét từ khóa vi phạm & hàng cấm', 'Đề thi, phao thi, vape, pod, replica, key lậu...', true), { fillW: true });
  append(cPol, toggleRow('Gắn cờ giá bất thường (1đ - 999đ)', 'Chặn tin rao giá tượng trưng 1đ để câu tương tác', true), { fillW: true });
  append(cPol, toggleRow('Bắt buộc Admin duyệt trước khi hiển thị', 'Nếu tắt: bài sạch không bị AI gắn cờ sẽ lên sàn ngay', true), { fillW: true });
  append(cPol, btn('Xem danh sách từ khóa chặn AI', DS.surface, DS.textPrimary, DS.outline, 40, 10, 12.5), { fillW: true });
  append(body, cPol, { fillW: true });

  // 3. Room DB Status Card
  const cDb = card('Room DB Sync Card', { p: 16, gap: 10 });
  addTxt(cDb, 'Trạng thái CSDL Room (UniTradeDatabase)', 14.5, DS.textPrimary, 'Bold');
  addTxt(cDb, 'Đồng bộ Room DB hoạt động • 26 tin & 48 sinh viên', 12, DS.primary, 'Bold');

  function statGridRow(cells) {
    const r = autoFrame('Stat Grid Row', { dir: 'HORIZONTAL', gap: 6 });
    for (const [val, lbl, colHex] of cells) {
      const box = autoFrame(`Cell ${lbl}`, { dir: 'VERTICAL', p: 10, gap: 2, r: 10, fills: solid(DS.surfaceVar), align: 'CENTER' });
      addTxt(box, val, 16, colHex, 'Bold');
      addTxt(box, lbl, 11, DS.textSecondary, 'Regular');
      append(r, box, { fillW: true, grow: 1 });
    }
    return r;
  }

  append(cDb, statGridRow([['48', 'Sinh viên', DS.textPrimary], ['26', 'Bài & Combo', DS.textPrimary], ['8', 'Nhu cầu', DS.textPrimary]]), { fillW: true });
  append(cDb, statGridRow([['12', 'Hồ sơ SV', DS.textPrimary], ['4', 'Tố cáo', DS.error], ['32', 'Thông báo', DS.primary]]), { fillW: true });

  const tkInfo = autoFrame('Tickets Info', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.primarySoft) });
  addTxt(tkInfo, 'Khiếu nại & yêu cầu hỗ trợ đã ghi nhận trong CSDL: 5', 12, DS.textSecondary, 'Medium', { fillW: true });
  append(cDb, tkInfo, { fillW: true });
  append(cDb, btn('Đồng bộ & Kiểm tra toàn vẹn CSDL', DS.primary, DS.white, null, 40, 10, 12.5), { fillW: true });
  append(cDb, btn('Mở Trung tâm Báo cáo & Khiếu nại', DS.surface, DS.textPrimary, DS.outline, 40, 10, 12.5), { fillW: true });
  append(body, cDb, { fillW: true });

  // 4. Logout Card
  const cOut = card('Session Card', { p: 16, gap: 10 });
  addTxt(cOut, 'Phiên làm việc Admin', 14, DS.textPrimary, 'Bold');
  append(cOut, btn('Đăng xuất khỏi phiên Quản trị', DS.surface, DS.error, DS.error, 42, 10, 13), { fillW: true });
  append(body, cOut, { fillW: true });

  append(screen, body, { fillW: true });
  append(screen, adminBottomNav(4), { fillW: true });
  return screen;
}

// ============================================================================
// MAIN EXECUTION
// ============================================================================
await initFonts();

const existing = figma.currentPage.children.filter(n => n.type === 'FRAME' || n.type === 'SECTION');
let startX = 0;
let startY = 0;
if (existing.length > 0) {
  startX = Math.round(Math.min(...existing.map(n => n.x)));
  startY = Math.round(Math.max(...existing.map(n => n.y + n.height)) + 260);
}

// Section Header Banner above the generated row
const headerBanner = autoFrame('HEADER - Admin Portal Đồng bộ 100% App Android', {
  dir: 'VERTICAL',
  p: 24,
  gap: 8,
  r: 16,
  fills: solid(DS.primaryDark),
});
addTxt(headerBanner, 'UNITRADE ADMIN PORTAL — ĐỒNG BỘ 100% APP ANDROID (8 MÀN HÌNH)', 24, DS.white, 'Bold');
addTxt(headerBanner, 'Bảng màu chuẩn Sinh viên (#F2FCF4 / #FFFFFF / #006C4A / #DBE5DD) • Bo góc chữ nhật (8dp–14dp) • Khớp 1:1 với mã nguồn Room DB', 14, DS.primaryContainer, 'Medium');
headerBanner.x = startX;
headerBanner.y = startY;
figma.currentPage.appendChild(headerBanner);

const builders = [
  buildScreen0_StudentSwitch,
  buildScreen1_Dashboard,
  buildScreen2a_ListingModeration,
  buildScreen2b_ComboAndDemands,
  buildScreen3_ModerationDetail,
  buildScreen4_StudentManagement,
  buildScreen5_ReportsAndAppeals,
  buildScreen6_SystemSettings,
];

const screenY = startY + Math.max(Math.round(headerBanner.height), 96) + 36;
const created = [headerBanner];
let curX = startX;

for (const makeScreen of builders) {
  const f = makeScreen();
  f.x = curX;
  f.y = screenY;
  figma.currentPage.appendChild(f);
  created.push(f);
  curX += Math.round(f.width) + 48;
}

figma.currentPage.selection = created;
figma.viewport.scrollAndZoomIntoView(created);
figma.notify('✓ Đã tạo xong 8 màn hình UniTrade Admin đồng bộ Android!', { timeout: 4000 });
