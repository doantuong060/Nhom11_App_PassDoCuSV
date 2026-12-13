// ============================================================================
// UniTrade - Full Admin Portal Figma Generator (16 Man Hinh - 2 Hang Ro Rang)
// Dong bo 100% app Android (AppPassCSinhVin_Nhom11) sang Figma Frames (412px)
// Cach chay: Mo plugin "UX Hero: Code Runner" -> Clear -> Dan code -> Run (Ctrl+Enter)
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
  const full = clean.length === 3 ? clean.split('').map(c => c + c).join('') : clean;
  const num = parseInt(full, 16);
  return { r: ((num >> 16) & 255) / 255, g: ((num >> 8) & 255) / 255, b: (num & 255) / 255 };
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
    if (opts.grow) child.layoutGrow = 1;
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
  return t;
}

function addTxt(parent, str, size, colorHex, weight, opts = {}) {
  return append(parent, txt(str, size, colorHex, weight, opts), opts);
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
    dir: 'HORIZONTAL', px, py, r, fills: solid(bgHex), stroke: strokeHex, align: 'CENTER', justify: 'CENTER',
  });
  addTxt(b, label, fontSize, textHex, 'Bold');
  return b;
}

function btn(label, bgHex, textHex, strokeHex = null, h = 40, r = 10, fontSize = 12) {
  const b = autoFrame(`Btn: ${label}`, {
    dir: 'HORIZONTAL', mainSize: 'AUTO', crossSize: 'FIXED', px: 14, h, r,
    fills: solid(bgHex), stroke: strokeHex, align: 'CENTER', justify: 'CENTER',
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
    dir: 'HORIZONTAL', crossSize: 'FIXED', h: 32, px: 18, fills: solid(DS.surface), align: 'CENTER', justify: 'SPACE_BETWEEN',
  });
  addTxt(sb, '16:04', 12, DS.textPrimary, 'SemiBold');
  addTxt(sb, '5G   Wi-Fi   100%', 11, DS.textSecondary, 'Medium');
  return sb;
}

function adminHeader(title, subtitle, rightBtnLabel = 'Về Sinh viên', extraIcon = null) {
  const h = autoFrame('Admin Top Header', {
    dir: 'HORIZONTAL', px: 16, py: 12, gap: 10, fills: solid(DS.surface), align: 'CENTER',
  });
  const leftWrap = autoFrame('Header Title Wrap', { dir: 'HORIZONTAL', gap: 10, align: 'CENTER' });
  const backBox = autoFrame('Back Icon', {
    dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 32, h: 32, r: 8,
    fills: solid(DS.surfaceVar), align: 'CENTER', justify: 'CENTER',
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
      dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 34, h: 34, r: 8,
      fills: solid(DS.surfaceSlate), stroke: DS.outline, align: 'CENTER', justify: 'CENTER',
    });
    addTxt(iconBox, extraIcon, 12.5, DS.primary, 'Bold');
    append(h, iconBox);
  }

  if (rightBtnLabel) {
    const sw = btn(rightBtnLabel, DS.primary, DS.white, null, 32, 8, 11);
    append(h, sw);
  }
  return h;
}

function searchBar(hint) {
  const s = autoFrame('Search Input', {
    dir: 'HORIZONTAL', crossSize: 'FIXED', h: 40, px: 12, gap: 8, r: 12,
    fills: solid(DS.surfaceVar), stroke: DS.outline, align: 'CENTER',
  });
  addTxt(s, 'Tìm:', 11.5, DS.primary, 'Bold');
  addTxt(s, hint, 12.5, DS.textTertiary, 'Regular', { fillW: true, grow: 1 });
  return s;
}

function chipRow(items) {
  const row = autoFrame('Filter Chips Row', { dir: 'HORIZONTAL', gap: 8, align: 'CENTER', clip: true });
  for (const [label, selected] of items) {
    const chip = autoFrame(`Chip: ${label}`, {
      dir: 'HORIZONTAL', crossSize: 'FIXED', h: 32, px: 12, r: 8,
      fills: solid(selected ? DS.primarySoft : DS.surface),
      stroke: selected ? DS.primary : DS.outline, align: 'CENTER', justify: 'CENTER',
    });
    addTxt(chip, label, 12, selected ? DS.primaryDark : DS.textSecondary, selected ? 'Bold' : 'Medium');
    append(row, chip);
  }
  return row;
}

function card(name, opts = {}) {
  return autoFrame(name, {
    dir: 'VERTICAL', p: opts.p ?? 14, gap: opts.gap ?? 10, r: opts.r ?? 14,
    fills: solid(opts.bg ?? DS.surface), stroke: opts.stroke ?? DS.outline, strokeW: 1, shadow: opts.shadow ?? false,
  });
}

function toggleSwitch(on = true) {
  const sw = autoFrame('Switch', {
    dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 46, h: 26, px: 3, r: 13,
    fills: solid(on ? DS.primary : '#CBD5E1'), align: 'CENTER', justify: on ? 'MAX' : 'MIN',
  });
  const knob = figma.createEllipse();
  knob.resize(20, 20);
  knob.fills = solid(DS.white);
  sw.appendChild(knob);
  return sw;
}

function segmentedTabs(activeIdx, postCnt = '9', comboCnt = '2', demandCnt = '3') {
  const segWrap = autoFrame('Segmented Wrap', { dir: 'VERTICAL', px: 16, pb: 10, fills: solid(DS.surface) });
  const seg = autoFrame('Segmented Switcher', { dir: 'HORIZONTAL', crossSize: 'FIXED', h: 44, p: 3, gap: 4, r: 10, fills: solid(DS.surfaceVar) });
  const defs = [['Bài đăng', postCnt], ['Combo', comboCnt], ['Nhu cầu', demandCnt]];
  defs.forEach(([lbl, cnt], idx) => {
    const active = idx === activeIdx;
    const t = autoFrame(`Tab ${lbl}`, {
      dir: 'HORIZONTAL', gap: 5, r: 8,
      fills: active ? solid(DS.surface) : [],
      shadow: active, align: 'CENTER', justify: 'CENTER',
    });
    addTxt(t, lbl, 12.5, active ? DS.textPrimary : DS.slate, 'Bold');
    append(t, badge(cnt, active ? DS.primary : '#E2E8F0', active ? DS.white : '#475569', null, 6, 6, 2, 10));
    append(seg, t, { fillW: true, grow: 1, fillH: true });
  });
  append(segWrap, seg, { fillW: true });
  return segWrap;
}

function adminBottomNav(activeIndex) {
  const tabs = [['Tổng quan', '□'], ['Kiểm duyệt', '✓'], ['Sinh viên', '◎'], ['Báo cáo', '!'], ['Hệ thống', '⚙']];
  const bar = autoFrame('Admin Bottom Nav', {
    dir: 'HORIZONTAL', crossSize: 'FIXED', h: 68, px: 6, py: 6, fills: solid(DS.surface), stroke: DS.outline, align: 'CENTER',
  });
  tabs.forEach(([label, icon], idx) => {
    const active = idx === activeIndex;
    const item = autoFrame(`Nav: ${label}`, {
      dir: 'VERTICAL', gap: 4, py: 6, r: 10, fills: active ? solid(DS.primarySoft) : [], align: 'CENTER', justify: 'CENTER',
    });
    const dot = autoFrame('Icon', {
      dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 24, h: 24, r: 6,
      fills: active ? solid(DS.primary) : solid(DS.surfaceVar), align: 'CENTER', justify: 'CENTER',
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
    dir: 'VERTICAL', mainSize: 'AUTO', crossSize: 'FIXED', w: 412, r: 24,
    fills: solid(DS.bg), stroke: DS.outline, strokeW: 2, clip: true, shadow: true,
  });
  append(screen, statusBar(), { fillW: true });
  return screen;
}

// ============================================================================
// HANG 1 (8 MAN HINH CHINH)
// ============================================================================

function buildScreen01_StudentSwitch() {
  const s = phoneScreen('01. Chuyển đổi Sinh viên → Admin (Hồ sơ & Modal)');
  const hdr = autoFrame('Profile Header', { dir: 'HORIZONTAL', px: 16, py: 14, fills: solid(DS.primary), align: 'CENTER', gap: 12 });
  const av = autoFrame('Avatar', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 46, h: 46, r: 12, fills: solid(DS.primaryContainer), align: 'CENTER', justify: 'CENTER' });
  addTxt(av, 'LH', 16, DS.primaryDark, 'Bold');
  append(hdr, av);
  const pInfo = autoFrame('Student Info', { dir: 'VERTICAL', gap: 2 });
  addTxt(pInfo, 'Lê Văn Hải', 16, DS.white, 'Bold', { fillW: true });
  addTxt(pInfo, 'MSSV: 2415053122316 • ĐH Sư phạm Kỹ thuật', 11.5, DS.primaryContainer, 'Medium', { fillW: true });
  append(hdr, pInfo, { fillW: true, grow: 1 });
  append(hdr, badge('ĐÃ XÁC MINH', DS.white, DS.primaryDark, null, 8, 8, 4, 10));
  append(s, hdr, { fillW: true });

  const body = autoFrame('Body', { dir: 'VERTICAL', p: 16, gap: 14 });
  addTxt(body, 'CỔNG QUẢN TRỊ & ĐỒNG BỘ', 11, DS.textTertiary, 'Bold', { fillW: true });

  const menuCard = card('Menu Chuyển Đổi Admin', { p: 14, gap: 10 });
  const row = autoFrame('menuSwitchToAdmin', { dir: 'HORIZONTAL', gap: 12, align: 'CENTER' });
  const shield = autoFrame('Shield', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 40, h: 40, r: 10, fills: solid(DS.primarySoft), stroke: DS.primary, align: 'CENTER', justify: 'CENTER' });
  addTxt(shield, 'AD', 13, DS.primaryDark, 'Bold');
  append(row, shield);
  const rowTxt = autoFrame('Row Texts', { dir: 'VERTICAL', gap: 2 });
  addTxt(rowTxt, 'Chuyển đổi sang tài khoản Admin', 14, DS.primaryDark, 'Bold', { fillW: true });
  addTxt(rowTxt, 'Đồng bộ Room DB • 11 mục đang chờ duyệt', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(row, rowTxt, { fillW: true, grow: 1 });
  append(row, badge('Mở Admin', DS.primary, DS.white, null, 8, 10, 5, 11));
  append(menuCard, row, { fillW: true });
  append(body, menuCard, { fillW: true });

  const modal = card('Dialog Xác nhận Chuyển Vai trò', { p: 16, gap: 12, stroke: DS.primary, shadow: true });
  append(modal, badge('CHUYỂN QUYỀN TRUY CẬP', DS.primarySoft, DS.primaryDark, null, 8, 8, 4, 10));
  addTxt(modal, 'Chuyển sang tài khoản Quản trị viên?', 15, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(modal, 'Hệ thống giữ lại tài khoản sinh viên (u_default) để chuyển về bất cứ lúc nào từ nút "Về Sinh viên" hoặc Tab Hệ thống.', 12, DS.textSecondary, 'Regular', { fillW: true });
  const sumBox = autoFrame('Summary Box', { dir: 'VERTICAL', p: 10, gap: 4, r: 10, fills: solid(DS.surfaceVar) });
  addTxt(sumBox, '• Tài khoản Admin: admin@ute.udn.vn (u_admin)', 11.5, DS.textPrimary, 'Medium', { fillW: true });
  addTxt(sumBox, '• Tin chờ duyệt: 9 · Thẻ SV: 2 · Tố cáo mở: 2', 11.5, DS.primaryDark, 'Bold', { fillW: true });
  append(modal, sumBox, { fillW: true });
  const actRow = autoFrame('Actions', { dir: 'HORIZONTAL', gap: 10 });
  append(actRow, btn('Ở lại Sinh viên', DS.surface, DS.textPrimary, DS.outline, 40, 10, 12), { fillW: true, grow: 1 });
  append(actRow, btn('Vào Cổng Admin', DS.primary, DS.white, null, 40, 10, 12), { fillW: true, grow: 1 });
  append(modal, actRow, { fillW: true });
  append(body, modal, { fillW: true });

  append(s, body, { fillW: true });
  return s;
}

function buildScreen02_Dashboard() {
  const s = phoneScreen('02. UniTrade Admin - Dashboard Tổng quan (Tab 1)');
  const top = autoFrame('Top Bar', { dir: 'HORIZONTAL', px: 16, py: 12, gap: 8, fills: solid(DS.surface), align: 'CENTER' });
  const brand = autoFrame('Brand', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 36, h: 36, r: 10, fills: solid(DS.primary), align: 'CENTER', justify: 'CENTER' });
  addTxt(brand, 'UT', 13, DS.white, 'Bold');
  append(top, brand);
  const bCol = autoFrame('Brand Text', { dir: 'VERTICAL', gap: 2 });
  const bRow = autoFrame('Title', { dir: 'HORIZONTAL', gap: 6, align: 'CENTER' });
  addTxt(bRow, 'UniTrade', 15, DS.textPrimary, 'Bold');
  append(bRow, badge('ADMIN', DS.primarySoft, DS.primaryDark, null, 6, 6, 2, 9.5));
  append(bCol, bRow);
  addTxt(bCol, 'Dashboard Tổng quan', 11, DS.textSecondary, 'Medium', { fillW: true });
  append(top, bCol, { fillW: true, grow: 1 });
  const notifBtn = autoFrame('Notif', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 34, h: 34, r: 8, fills: solid(DS.surfaceSlate), stroke: DS.outline, align: 'CENTER', justify: 'CENTER' });
  addTxt(notifBtn, '2', 11.5, DS.error, 'Bold');
  append(top, notifBtn);
  append(top, btn('Về Sinh viên', DS.primary, DS.white, null, 32, 8, 11));
  append(s, top, { fillW: true });
  append(s, divider(), { fillW: true });

  const body = autoFrame('Body', { dir: 'VERTICAL', p: 16, gap: 12 });
  const hero = card('Welcome Banner', { p: 14, gap: 6 });
  const hRow = autoFrame('Top', { dir: 'HORIZONTAL', align: 'CENTER', justify: 'SPACE_BETWEEN' });
  addTxt(hRow, 'Trung tâm Quản trị UniTrade', 11.5, DS.primary, 'Bold');
  append(hRow, badge('Hôm nay', DS.primarySoft, DS.primaryDark, null, 6, 8, 3, 10));
  append(hero, hRow, { fillW: true });
  addTxt(hero, 'Chào buổi chiều, Admin', 17, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(hero, '● Hệ thống ổn định · 99.98% Uptime · Room DB v2 Đồng bộ', 11.5, DS.textSecondary, 'Medium', { fillW: true });
  append(body, hero, { fillW: true });

  function kpi(label, value, tag, sub, acc, tBg, tTxt) {
    const t = card(`KPI ${label}`, { p: 12, gap: 6 });
    const tr = autoFrame('Top', { dir: 'HORIZONTAL', align: 'CENTER', justify: 'SPACE_BETWEEN' });
    addTxt(tr, label, 11, DS.textSecondary, 'Bold');
    append(tr, badge(tag, tBg, tTxt, null, 6, 6, 2, 9.5));
    append(t, tr, { fillW: true });
    addTxt(t, value, 22, acc, 'Bold');
    addTxt(t, sub, 11, DS.primary, 'Bold');
    return t;
  }
  const r1 = autoFrame('KPI R1', { dir: 'HORIZONTAL', gap: 10 });
  append(r1, kpi('Tổng sinh viên', '48', '2 xác minh', 'Quản lý hồ sơ ›', DS.textPrimary, DS.warningBg, DS.warningAmber), { fillW: true, grow: 1 });
  append(r1, kpi('Bài đăng hiện hữu', '19', '100% chuẩn', 'Thống kê Campus ›', DS.primary, DS.primarySoft, DS.primaryDark), { fillW: true, grow: 1 });
  append(body, r1, { fillW: true });
  const r2 = autoFrame('KPI R2', { dir: 'HORIZONTAL', gap: 10 });
  append(r2, kpi('Chờ duyệt tin & combo', '9', '3 AI cờ', 'Xử lý ngay ›', DS.warningAmber, DS.warningBg, DS.warning), { fillW: true, grow: 1 });
  append(r2, kpi('Báo cáo vi phạm', '2', 'Cần xử lý', 'Xem khiếu nại ›', DS.error, DS.errorBg, DS.errorDark), { fillW: true, grow: 1 });
  append(body, r2, { fillW: true });

  // Chart
  const chart = card('Chart', { p: 14, gap: 10 });
  const cHead = autoFrame('Head', { dir: 'HORIZONTAL', align: 'CENTER', justify: 'SPACE_BETWEEN' });
  const cL = autoFrame('Titles', { dir: 'VERTICAL', gap: 2 });
  addTxt(cL, 'Hoạt động sàn UniTrade', 14, DS.textPrimary, 'Bold');
  addTxt(cL, 'Tin đăng & giao dịch từ Room DB', 11, DS.textSecondary, 'Regular');
  append(cHead, cL, { fillW: true, grow: 1 });
  const tg = autoFrame('Toggle', { dir: 'HORIZONTAL', p: 3, gap: 4, r: 8, fills: solid(DS.surfaceVar) });
  append(tg, badge('Tuần', DS.primary, DS.white, null, 6, 10, 4, 10.5));
  append(tg, badge('Tháng', DS.surface, DS.textSecondary, null, 6, 10, 4, 10.5));
  append(cHead, tg);
  append(chart, cHead, { fillW: true });
  const bars = autoFrame('Bars', { dir: 'HORIZONTAL', crossSize: 'FIXED', h: 86, pt: 6, gap: 10, align: 'MAX', justify: 'SPACE_BETWEEN' });
  for (const [d, v, h, p] of [['T2', 2, 24, false], ['T3', 3, 36, false], ['T4', 4, 48, false], ['T5', 3, 36, false], ['T6', 6, 66, true], ['T7', 5, 56, false], ['CN', 4, 46, false]]) {
    const col = autoFrame(`B ${d}`, { dir: 'VERTICAL', gap: 3, align: 'CENTER', justify: 'MAX' });
    addTxt(col, String(v), 10, p ? DS.primary : DS.slate, p ? 'Bold' : 'Medium');
    append(col, rectBox('Bar', 20, h, p ? DS.primary : DS.indigoBar, 6));
    addTxt(col, d, 11, p ? DS.primary : DS.textSecondary, p ? 'Bold' : 'Regular');
    append(bars, col, { fillW: true, grow: 1 });
  }
  append(chart, bars, { fillW: true });
  append(body, chart, { fillW: true });

  // Student ID Queue Block
  const qHdr = autoFrame('Queue Hdr', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  addTxt(qHdr, 'Hàng đợi duyệt thẻ SV (2)', 13.5, DS.textPrimary, 'Bold');
  addTxt(qHdr, 'Xem tất cả ›', 11.5, DS.primary, 'Bold');
  append(body, qHdr, { fillW: true });
  const svQ = card('Student Quick Approve', { p: 12, gap: 8 });
  addTxt(svQ, 'Nguyễn Minh Tuấn • MSSV: 2415053122301', 13, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(svQ, 'Khoa Công nghệ Số · ĐH Sư phạm Kỹ thuật', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  const svBtns = autoFrame('Btns', { dir: 'HORIZONTAL', gap: 8 });
  append(svBtns, btn('Từ chối', DS.surface, DS.error, DS.errorBorder, 32, 8, 11), { fillW: true, grow: 1 });
  append(svBtns, btn('Duyệt nhanh', DS.primary, DS.white, null, 32, 8, 11), { fillW: true, grow: 1 });
  append(svQ, svBtns, { fillW: true });
  append(body, svQ, { fillW: true });

  // Eco Banner
  const eco = card('Eco Banner', { p: 14, gap: 8, bg: DS.primary, stroke: DS.primaryDark });
  addTxt(eco, 'Tác động Xanh Eco-Campus · 84.5 kg CO₂ · 52 món', 13, DS.white, 'Bold', { fillW: true });
  append(body, eco, { fillW: true });

  append(s, body, { fillW: true });
  append(s, adminBottomNav(0), { fillW: true });
  return s;
}

function buildScreen03_ListingModeration() {
  const s = phoneScreen('03. Kiểm duyệt Bài đăng (Tab 2a)');
  append(s, adminHeader('Kiểm duyệt tin đăng', 'ADMIN PORTAL • AI Auto-Moderation'), { fillW: true });
  append(s, segmentedTabs(0), { fillW: true });

  const stats = autoFrame('Stats Row', { dir: 'HORIZONTAL', px: 14, pb: 10, gap: 6, fills: solid(DS.surface) });
  for (const [k, v, c] of [['CHỜ DUYỆT', '5', '#D97706'], ['AI GẮN CỜ', '3', DS.warningAmber], ['BỊ TỐ CÁO', '2', DS.error], ['ĐÃ GỠ / SỬA', '1', DS.textPrimary]]) {
    const b = autoFrame(k, { dir: 'VERTICAL', p: 8, gap: 2, r: 10, fills: solid(DS.surfaceVar), align: 'CENTER' });
    addTxt(b, k, 9.5, DS.textSecondary, 'Bold');
    addTxt(b, v, 17, c, 'Bold');
    append(stats, b, { fillW: true, grow: 1 });
  }
  append(s, stats, { fillW: true });

  const tb = autoFrame('Toolbar', { dir: 'VERTICAL', px: 16, pb: 10, gap: 8, fills: solid(DS.surface) });
  append(tb, searchBar('Tìm theo tên bài đăng hoặc sinh viên...'), { fillW: true });
  append(tb, chipRow([['Chờ duyệt mới (5)', true], ['AI gắn cờ (3)', false], ['Bị tố cáo (2)', false], ['Đã gỡ (1)', false]]), { fillW: true });
  append(s, tb, { fillW: true });
  append(s, divider(), { fillW: true });

  const feed = autoFrame('Feed', { dir: 'VERTICAL', p: 16, gap: 12 });
  const c1 = card('AI Flagged Listing', { p: 14, gap: 10 });
  const c1Top = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  append(c1Top, badge('AI GẮN CỜ • TỪ KHÓA CẤM', DS.warningBg, DS.warningAmber, DS.warningBorder, 8));
  addTxt(c1Top, '5 phút trước', 11, DS.textTertiary, 'Regular');
  append(c1, c1Top, { fillW: true });
  const c1Row = autoFrame('Item', { dir: 'HORIZONTAL', gap: 12, align: 'CENTER' });
  const th1 = autoFrame('Thumb', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 66, h: 66, r: 10, fills: solid(DS.surfaceVar), stroke: DS.outline, align: 'CENTER', justify: 'CENTER' });
  addTxt(th1, 'ẢNH', 11, DS.primary, 'Bold');
  append(c1Row, th1);
  const m1 = autoFrame('Meta', { dir: 'VERTICAL', gap: 3 });
  addTxt(m1, 'Bán bộ đề thi Giải tích 1 & phao thi photo', 14, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(m1, '50.000đ • Sách & Giáo trình', 12.5, DS.primary, 'Bold', { fillW: true });
  addTxt(m1, 'Trần Văn Minh (ĐH Bách khoa) • Cổng A', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(c1Row, m1, { fillW: true, grow: 1 });
  append(c1, c1Row, { fillW: true });
  const warnBox = autoFrame('Warn Box', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.warningBg), stroke: DS.warningBorder });
  addTxt(warnBox, 'AI: Phát hiện từ khóa nhạy cảm ("đề thi", "phao thi") cần Admin xác minh.', 12, DS.warning, 'Bold', { fillW: true });
  append(c1, warnBox, { fillW: true });
  const act1 = autoFrame('Acts', { dir: 'HORIZONTAL', gap: 8 });
  append(act1, btn('Chi tiết', DS.surface, DS.textPrimary, DS.outline, 38, 10, 12));
  append(act1, btn('Cần sửa', DS.surface, DS.warningAmber, DS.warningBorder, 38, 10, 12));
  append(act1, btn('Duyệt lên sàn', DS.primary, DS.white, null, 38, 10, 12), { fillW: true, grow: 1 });
  append(c1, act1, { fillW: true });
  append(feed, c1, { fillW: true });

  const c2 = card('Clean Pending Listing', { p: 14, gap: 10 });
  const c2Top = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  append(c2Top, badge('CHỜ DUYỆT MỚI', DS.primarySoft, DS.primaryDark, null, 8));
  addTxt(c2Top, '14 phút trước', 11, DS.textTertiary, 'Regular');
  append(c2, c2Top, { fillW: true });
  addTxt(c2, 'Bình giữ nhiệt Lock&Lock 500ml còn mới 95% • 120.000đ', 14, DS.textPrimary, 'Bold', { fillW: true });
  const okBox = autoFrame('Ok', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.primarySoft) });
  addTxt(okBox, '✓ AI Auto-Moderation: Nội dung hợp lệ, không có từ khóa vi phạm.', 12, DS.primaryDark, 'Medium', { fillW: true });
  append(c2, okBox, { fillW: true });
  append(feed, c2, { fillW: true });

  append(s, feed, { fillW: true });
  append(s, adminBottomNav(1), { fillW: true });
  return s;
}

function buildScreen04_ComboModeration() {
  const s = phoneScreen('04. Kiểm duyệt Combo (Tab 2b)');
  append(s, adminHeader('UniTrade Admin', 'ADMIN PORTAL • Duyệt Combo', 'Về Sinh viên', '2'), { fillW: true });
  append(s, segmentedTabs(1), { fillW: true });

  const tb = autoFrame('Toolbar', { dir: 'VERTICAL', px: 16, pb: 10, gap: 8, fills: solid(DS.surface) });
  append(tb, chipRow([['Chờ duyệt', true], ['AI đã gắn cờ (5)', false], ['Đã xử lý hôm nay', false]]), { fillW: true });
  const sub = autoFrame('Sub', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  addTxt(sub, '● 2 combo đang chờ duyệt', 12, DS.textSecondary, 'Bold');
  addTxt(sub, 'Tự động quét AI 100%', 11, DS.primary, 'Bold');
  append(tb, sub, { fillW: true });
  append(s, tb, { fillW: true });
  append(s, divider(), { fillW: true });

  const body = autoFrame('Body', { dir: 'VERTICAL', p: 16, gap: 12 });
  const cc1 = card('Combo Card 1', { p: 14, gap: 10 });
  const top1 = autoFrame('Seller', { dir: 'HORIZONTAL', gap: 10, align: 'CENTER' });
  const av = autoFrame('Av', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 34, h: 34, r: 10, fills: solid(DS.primarySoft), align: 'CENTER', justify: 'CENTER' });
  addTxt(av, 'H', 13, DS.primaryDark, 'Bold');
  append(top1, av);
  const sCol = autoFrame('Col', { dir: 'VERTICAL', gap: 1 });
  addTxt(sCol, 'Trần Quốc Huy', 13.5, DS.textPrimary, 'Bold');
  addTxt(sCol, 'ĐH Bách khoa • KTX Khu A', 11, DS.textSecondary, 'Regular');
  append(top1, sCol, { fillW: true, grow: 1 });
  append(top1, badge('AI gắn cờ', DS.warningBg, DS.warningAmber, DS.warningBorder, 8));
  append(cc1, top1, { fillW: true });

  const cBody = autoFrame('Preview', { dir: 'HORIZONTAL', gap: 12, align: 'CENTER' });
  const th = autoFrame('Thumb', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 72, h: 72, r: 10, fills: solid(DS.surfaceVar), stroke: DS.outline, align: 'CENTER', justify: 'CENTER' });
  addTxt(th, 'COMBO', 11, DS.primary, 'Bold');
  append(cBody, th);
  const cMeta = autoFrame('Meta', { dir: 'VERTICAL', gap: 4 });
  addTxt(cMeta, 'Combo phòng trọ KTX (4 món)', 14.5, DS.textPrimary, 'Bold', { fillW: true });
  const pRow = autoFrame('Price', { dir: 'HORIZONTAL', gap: 8, align: 'CENTER' });
  addTxt(pRow, '180.000đ', 14.5, DS.primary, 'Bold');
  addTxt(pRow, '250.000đ', 12, DS.textTertiary, 'Regular', { strike: true });
  append(pRow, badge('Tiết kiệm 28%', DS.primarySoft, DS.primaryDark, null, 6, 6, 2, 10));
  append(cMeta, pRow);
  addTxt(cMeta, '• Giáo trình, Đèn LED, Bàn gấp, Ấm nước', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(cBody, cMeta, { fillW: true, grow: 1 });
  append(cc1, cBody, { fillW: true });
  addTxt(cc1, 'Kiểm tra chi tiết từng món ▸', 12, DS.primary, 'Bold');
  const cActs = autoFrame('Acts', { dir: 'HORIZONTAL', gap: 8 });
  append(cActs, btn('Yêu cầu sửa', DS.surface, DS.warningAmber, DS.warningBorder, 38, 10, 12), { fillW: true, grow: 1 });
  append(cActs, btn('Duyệt combo', DS.primary, DS.white, null, 38, 10, 12), { fillW: true, grow: 1 });
  append(cc1, cActs, { fillW: true });
  append(body, cc1, { fillW: true });

  const cc2 = card('Combo Card 2 (Clean)', { p: 14, gap: 8 });
  const top2 = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  addTxt(top2, 'Lê Minh Anh • ĐH SPKT', 13, DS.textPrimary, 'Bold');
  append(top2, badge('Chờ duyệt', DS.primarySoft, DS.primaryDark, null, 8));
  append(cc2, top2, { fillW: true });
  addTxt(cc2, 'Combo 3 món tân sinh viên CNTT • 150.000đ', 14, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(cc2, '✓ Giá hợp lý sinh viên • 3 ảnh rõ nét', 12, DS.primaryDark, 'Medium', { fillW: true });
  append(body, cc2, { fillW: true });

  append(s, body, { fillW: true });
  append(s, adminBottomNav(1), { fillW: true });
  return s;
}

function buildScreen05_DemandModeration() {
  const s = phoneScreen('05. Kiểm duyệt Nhu cầu tìm mua (Tab 2c)');
  append(s, adminHeader('UniTrade Admin', 'ADMIN PORTAL • Nhu cầu tìm mua', 'Về Sinh viên', '3'), { fillW: true });
  append(s, segmentedTabs(2), { fillW: true });

  const tb = autoFrame('Toolbar', { dir: 'VERTICAL', px: 16, pb: 10, gap: 8, fills: solid(DS.surface) });
  append(tb, chipRow([['Chờ duyệt (3)', true], ['AI đã gắn cờ (1)', false], ['Đang tìm công khai', false]]), { fillW: true });
  append(s, tb, { fillW: true });
  append(s, divider(), { fillW: true });

  const body = autoFrame('Demand Feed', { dir: 'VERTICAL', p: 16, gap: 12 });

  // Demand 1: AI Flagged
  const d1 = card('Demand AI Flagged', { p: 14, gap: 10 });
  const d1Top = autoFrame('Header', { dir: 'HORIZONTAL', gap: 10, align: 'CENTER' });
  const av1 = autoFrame('Av', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 36, h: 36, r: 10, fills: solid(DS.warningBg), stroke: DS.warningBorder, align: 'CENTER', justify: 'CENTER' });
  addTxt(av1, 'Đ', 13, DS.warningAmber, 'Bold');
  append(d1Top, av1);
  const dt1 = autoFrame('Meta', { dir: 'VERTICAL', gap: 1 });
  addTxt(dt1, 'Phạm Hoàng Đạt', 13.5, DS.textPrimary, 'Bold');
  addTxt(dt1, 'ĐH Bách khoa • MSSV: 102210199', 11, DS.textSecondary, 'Regular');
  append(d1Top, dt1, { fillW: true, grow: 1 });
  append(d1Top, badge('AI gắn cờ', DS.warningBg, DS.warningAmber, DS.warningBorder, 8));
  append(d1, d1Top, { fillW: true });
  addTxt(d1, 'Cần mua đề thi năm ngoái môn Giải tích 1', 14.5, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(d1, 'Ngân sách: Tối đa 150.000đ • Công khai • KTX Khu A', 12, DS.primary, 'Bold', { fillW: true });
  const wBox = autoFrame('AI Alert', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.warningBg), stroke: DS.warningBorder });
  addTxt(wBox, '[!] Lý do AI: Nghi ngờ nội dung liên quan tài liệu thi cử bị cấm.', 12, DS.warning, 'Bold', { fillW: true });
  append(d1, wBox, { fillW: true });
  const da1 = autoFrame('Actions', { dir: 'HORIZONTAL', gap: 6 });
  append(da1, btn('Giữ lại', DS.primary, DS.white, null, 38, 10, 12), { fillW: true, grow: 1 });
  append(da1, btn('Ẩn nhu cầu', DS.surface, DS.textPrimary, DS.outline, 38, 10, 12), { fillW: true, grow: 1 });
  append(da1, btn('Cảnh cáo', DS.error, DS.white, null, 38, 10, 12), { fillW: true, grow: 1 });
  append(d1, da1, { fillW: true });
  append(body, d1, { fillW: true });

  // Demand 2: Clean
  const d2 = card('Demand Clean', { p: 14, gap: 8 });
  const d2Top = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  addTxt(d2Top, 'Trần Thảo Vy • ĐH Kinh tế', 13, DS.textPrimary, 'Bold');
  append(d2Top, badge('Hợp lệ • Chờ kích hoạt', DS.primarySoft, DS.primaryDark, null, 8));
  append(d2, d2Top, { fillW: true });
  addTxt(d2, 'Tìm mua máy tính Casio fx-580VN X cũ giá sinh viên', 14, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(d2, 'Ngân sách: 250.000đ - 350.000đ • Sẵn 4 tin khớp tự động', 12, DS.primary, 'Bold', { fillW: true });
  const da2 = autoFrame('Actions', { dir: 'HORIZONTAL', gap: 8 });
  append(da2, btn('Ẩn nhu cầu', DS.surface, DS.textPrimary, DS.outline, 38, 10, 12));
  append(da2, btn('Duyệt & Ghép gợi ý ngay', DS.primary, DS.white, null, 38, 10, 12), { fillW: true, grow: 1 });
  append(d2, da2, { fillW: true });
  append(body, d2, { fillW: true });

  append(s, body, { fillW: true });
  append(s, adminBottomNav(1), { fillW: true });
  return s;
}

function buildScreen06_StudentManagement() {
  const s = phoneScreen('06. Quản lý Sinh viên & Duyệt thẻ (Tab 3)');
  append(s, adminHeader('Quản lý sinh viên', 'ADMIN PORTAL • Duyệt thẻ & Uy tín', 'Về Sinh viên', '≡'), { fillW: true });

  const tb = autoFrame('Toolbar', { dir: 'VERTICAL', px: 16, pb: 10, gap: 8, fills: solid(DS.surface) });
  append(tb, searchBar('Tìm tên sinh viên, MSSV, trường hoặc khoa...'), { fillW: true });
  const sso = autoFrame('SSO Sync', { dir: 'HORIZONTAL', px: 12, py: 8, gap: 8, r: 10, fills: solid(DS.primarySoft), align: 'CENTER' });
  addTxt(sso, '●', 10, DS.primary, 'Bold');
  addTxt(sso, 'Đồng bộ SSO Campus • 46/48 sinh viên đã xác minh', 11, DS.primaryDark, 'Bold', { fillW: true, grow: 1 });
  append(sso, badge('2 chờ duyệt', DS.warningBg, DS.warningAmber, DS.warningBorder, 6, 8, 3, 10));
  append(tb, sso, { fillW: true });
  append(tb, chipRow([['Chờ duyệt thẻ (2)', true], ['Tất cả SV (48)', false], ['Đã xác minh (45)', false], ['Cảnh cáo (1)', false]]), { fillW: true });
  append(s, tb, { fillW: true });
  append(s, divider(), { fillW: true });

  const feed = autoFrame('Feed', { dir: 'VERTICAL', p: 16, gap: 12 });
  const sc1 = card('Priority Card', { p: 14, gap: 10 });
  const sc1Top = autoFrame('Hdr', { dir: 'HORIZONTAL', gap: 10, align: 'CENTER' });
  const av1 = autoFrame('Av', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 40, h: 40, r: 10, fills: solid(DS.warningBg), stroke: DS.warningBorder, align: 'CENTER', justify: 'CENTER' });
  addTxt(av1, 'MT', 13, DS.warningAmber, 'Bold');
  append(sc1Top, av1);
  const st1 = autoFrame('Info', { dir: 'VERTICAL', gap: 2 });
  addTxt(st1, 'Nguyễn Minh Tuấn • MSSV: 2415053122301', 13.5, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(st1, 'Khoa Công nghệ Số • ĐH Sư phạm Kỹ thuật', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(sc1Top, st1, { fillW: true, grow: 1 });
  append(sc1Top, badge('CHỜ DUYỆT', DS.warningBg, DS.warningAmber, DS.warningBorder, 8));
  append(sc1, sc1Top, { fillW: true });

  const idBox = autoFrame('ID Box', { dir: 'VERTICAL', p: 12, gap: 6, r: 10, fills: solid(DS.surfaceVar), stroke: DS.outline });
  addTxt(idBox, 'ẢNH THẺ SINH VIÊN ĐÃ TẢI LÊN (MẶT TRƯỚC)', 10, DS.textTertiary, 'Bold');
  const idImg = autoFrame('ID Preview', { dir: 'HORIZONTAL', crossSize: 'FIXED', h: 86, r: 8, fills: solid(DS.white), stroke: DS.outline, align: 'CENTER', justify: 'CENTER' });
  addTxt(idImg, 'Thẻ SV: 2415053122301 • Hợp lệ (Khớp SSO Trường)', 12, DS.primary, 'Bold');
  append(idBox, idImg, { fillW: true });
  append(sc1, idBox, { fillW: true });

  const sActs = autoFrame('Acts', { dir: 'HORIZONTAL', gap: 8 });
  append(sActs, btn('Từ chối thẻ', DS.surface, DS.error, DS.errorBorder, 38, 10, 12), { fillW: true, grow: 1 });
  append(sActs, btn('Phê duyệt xác minh', DS.primary, DS.white, null, 38, 10, 12), { fillW: true, grow: 1 });
  append(sc1, sActs, { fillW: true });
  append(feed, sc1, { fillW: true });

  const sc2 = card('Verified Student', { p: 14, gap: 6 });
  const sc2Top = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  addTxt(sc2Top, 'Lê Văn Hải • MSSV: 2415053122316', 13.5, DS.textPrimary, 'Bold');
  append(sc2Top, badge('ĐÃ XÁC MINH', DS.primarySoft, DS.primaryDark, null, 8));
  append(sc2, sc2Top, { fillW: true });
  addTxt(sc2, 'ĐH SPKT • Uy tín 4.9★ • 8 giao dịch · 0 cảnh báo', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  append(feed, sc2, { fillW: true });

  append(s, feed, { fillW: true });
  append(s, adminBottomNav(2), { fillW: true });
  return s;
}

function buildScreen07_ReportsAndAppeals() {
  const s = phoneScreen('07. Báo cáo & Khiếu nại (Tab 4)');
  append(s, adminHeader('Báo cáo & Khiếu nại', 'ADMIN PORTAL • Trung tâm xử lý vi phạm'), { fillW: true });

  const kpis = autoFrame('3 KPI', { dir: 'HORIZONTAL', px: 16, pb: 10, gap: 6, fills: solid(DS.surface) });
  for (const [k, v, c] of [['TỐ CÁO MỞ', '2', DS.error], ['KHIẾU NẠI MỞ', '1', DS.warning], ['ĐÃ XỬ LÝ', '4', DS.primary]]) {
    const b = autoFrame(k, { dir: 'VERTICAL', py: 9, px: 6, gap: 2, r: 10, fills: solid(DS.surfaceVar), align: 'CENTER' });
    addTxt(b, k, 10, DS.textSecondary, 'Bold');
    addTxt(b, v, 18, c, 'Bold');
    append(kpis, b, { fillW: true, grow: 1 });
  }
  append(s, kpis, { fillW: true });

  const tb = autoFrame('Toolbar', { dir: 'VERTICAL', px: 16, pb: 8, gap: 8, fills: solid(DS.surface) });
  append(tb, searchBar('Tìm theo tên bài đăng, người bán hoặc lý do...'), { fillW: true });
  append(tb, chipRow([['Tố cáo mở (2)', true], ['Khiếu nại & Lỗi (1)', false], ['Đã xử lý (4)', false], ['Tất cả', false]]), { fillW: true });
  append(s, tb, { fillW: true });
  append(s, divider(), { fillW: true });

  const feed = autoFrame('Feed', { dir: 'VERTICAL', p: 16, gap: 12 });
  const rc1 = card('Report Card', { p: 14, gap: 10 });
  const rTop = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  append(rTop, badge('CHỜ XỬ LÝ • 2 báo cáo', DS.errorBg, DS.error, DS.errorBorder, 8));
  addTxt(rTop, '13/12 15:20', 11, DS.textTertiary, 'Regular');
  append(rc1, rTop, { fillW: true });
  addTxt(rc1, 'Tai nghe AirPods Rep 1:1 mới nguyên seal • 190.000đ', 14, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(rc1, 'Người đăng: Hoàng Anh • Tố cáo bởi: Minh Khoa', 11.5, DS.textSecondary, 'Regular', { fillW: true });
  const rReason = autoFrame('Reason', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.errorBg), stroke: DS.errorBorder });
  addTxt(rReason, 'Lý do: Hàng giả / Rep 1:1 vi phạm quy chế sàn sinh viên.', 12, DS.error, 'Bold', { fillW: true });
  append(rc1, rReason, { fillW: true });
  const rActs = autoFrame('Acts', { dir: 'HORIZONTAL', gap: 8 });
  append(rActs, btn('Chi tiết', DS.surface, DS.textPrimary, DS.outline, 40, 10, 12));
  append(rActs, btn('Bỏ qua', DS.surface, DS.textPrimary, DS.outline, 40, 10, 12));
  append(rActs, btn('Gỡ & Cảnh báo', DS.error, DS.white, null, 40, 10, 12), { fillW: true, grow: 1 });
  append(rc1, rActs, { fillW: true });
  append(feed, rc1, { fillW: true });

  const tc = card('Support Appeal Card', { p: 14, gap: 10 });
  const tTop = autoFrame('Top', { dir: 'HORIZONTAL', gap: 6, align: 'CENTER' });
  append(tTop, badge('KHÁNG NGHỊ THẺ SV', DS.infoBg, DS.info, null, 8));
  append(tTop, badge('CHỜ PHẢN HỒI', DS.errorBg, DS.error, DS.errorBorder, 8));
  addTxt(tTop, '14:40', 11, DS.textTertiary, 'Regular', { fillW: true, grow: 1, align: 'RIGHT' });
  append(tc, tTop, { fillW: true });
  addTxt(tc, 'Trần Thảo Vy • 2415053122398 • Khoa Kinh tế', 13.5, DS.textPrimary, 'Bold', { fillW: true });
  const tMsg = autoFrame('Msg', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.surfaceVar) });
  addTxt(tMsg, 'Em đã chụp lại ảnh thẻ sinh viên rõ nét hơn nhờ Admin duyệt lại giúp em.', 12, DS.textSecondary, 'Regular', { fillW: true });
  append(tc, tMsg, { fillW: true });
  const tActs = autoFrame('Acts', { dir: 'HORIZONTAL', gap: 8 });
  append(tActs, btn('Hồ sơ SV', DS.surface, DS.textPrimary, DS.outline, 40, 10, 12));
  append(tActs, btn('Đánh dấu đã xử lý', DS.primary, DS.white, null, 40, 10, 12), { fillW: true, grow: 1 });
  append(tc, tActs, { fillW: true });
  append(feed, tc, { fillW: true });

  append(s, feed, { fillW: true });
  append(s, adminBottomNav(3), { fillW: true });
  return s;
}

function buildScreen08_SystemSettings() {
  const s = phoneScreen('08. Hệ thống Quản trị & Mở rộng (Tab 5)');
  append(s, adminHeader('Hệ thống Quản trị', 'ADMIN PORTAL • Cấu hình & Room DB'), { fillW: true });
  append(s, divider(), { fillW: true });

  const body = autoFrame('Body', { dir: 'VERTICAL', p: 16, gap: 12 });

  // Account
  const cAcc = card('Account Card', { p: 14, gap: 10 });
  const aRow = autoFrame('Row', { dir: 'HORIZONTAL', gap: 10, align: 'CENTER' });
  const sh = autoFrame('Shield', { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 44, h: 44, r: 8, fills: solid(DS.primary), align: 'CENTER', justify: 'CENTER' });
  addTxt(sh, 'AD', 14, DS.white, 'Bold');
  append(aRow, sh);
  const aTxt = autoFrame('Txt', { dir: 'VERTICAL', gap: 2 });
  addTxt(aTxt, 'Ban Quản Trị UniTrade', 15, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(aTxt, 'admin@ute.udn.vn • ĐH SPKT', 12, DS.textSecondary, 'Regular', { fillW: true });
  append(aRow, aTxt, { fillW: true, grow: 1 });
  append(aRow, badge('ADMIN', DS.primarySoft, DS.primary, null, 8));
  append(cAcc, aRow, { fillW: true });
  append(cAcc, btn('Chuyển về tài khoản Sinh viên', DS.primary, DS.white, null, 40, 10, 12.5), { fillW: true });
  append(body, cAcc, { fillW: true });

  // AI Policies
  const cPol = card('AI Policy', { p: 14, gap: 8 });
  addTxt(cPol, 'Chính sách AI Auto-Moderation', 14, DS.textPrimary, 'Bold');
  for (const t of ['Quét từ khóa vi phạm & hàng cấm', 'Gắn cờ giá bất thường (1đ - 999đ)', 'Bắt buộc Admin duyệt trước khi hiển thị']) {
    const r = autoFrame(t, { dir: 'HORIZONTAL', p: 10, gap: 8, r: 10, fills: solid(DS.surfaceVar), align: 'CENTER' });
    addTxt(r, t, 12, DS.textPrimary, 'Bold', { fillW: true, grow: 1 });
    append(r, toggleSwitch(true));
    append(cPol, r, { fillW: true });
  }
  append(cPol, btn('Xem danh sách 22 từ khóa chặn AI', DS.surface, DS.textPrimary, DS.outline, 38, 10, 12), { fillW: true });
  append(body, cPol, { fillW: true });

  // Extended Ops Tools Card (Matches new Android Card 3B)
  const cExt = card('Quản trị chuyên sâu & Thống kê', { p: 14, gap: 8 });
  addTxt(cExt, 'Quản trị chuyên sâu & Thống kê', 14, DS.textPrimary, 'Bold');
  for (const [title, cnt] of [
    ['Nhật ký hoạt động (Audit Log)', '12'],
    ['Mẫu lý do kiểm duyệt & từ chối', '8'],
    ['Phân quyền Quản trị & CTV Campus', '4'],
    ['Thống kê theo Trường & Danh mục', '›'],
  ]) {
    const r = autoFrame(title, { dir: 'HORIZONTAL', p: 10, gap: 8, r: 10, fills: solid(DS.surfaceVar), align: 'CENTER' });
    addTxt(r, title, 12.5, DS.textPrimary, 'Bold', { fillW: true, grow: 1 });
    append(r, badge(cnt, cnt === '12' ? DS.primary : DS.primarySoft, cnt === '12' ? DS.white : DS.primary, null, 6, 8, 2, 10.5));
    append(cExt, r, { fillW: true });
  }
  append(body, cExt, { fillW: true });

  append(body, btn('Đăng xuất khỏi phiên Quản trị', DS.surface, DS.error, DS.error, 40, 10, 12.5), { fillW: true });
  append(s, body, { fillW: true });
  append(s, adminBottomNav(4), { fillW: true });
  return s;
}

// ============================================================================
// HANG 2 (8 MAN HINH CHI TIET, HOP THOAI & QUAN TRI CHUYEN SAU)
// ============================================================================

function buildScreen09_DetailSingle() {
  const s = phoneScreen('09. Chi tiết Kiểm duyệt Tin lẻ');
  append(s, adminHeader('Chi tiết kiểm duyệt', 'ADMIN PORTAL • #post_179712', 'Xem như SV'), { fillW: true });
  append(s, divider(), { fillW: true });

  const body = autoFrame('Body', { dir: 'VERTICAL', p: 16, gap: 12 });
  const cInfo = card('Product Info', { p: 14, gap: 10 });
  const bRow = autoFrame('Tags', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  append(bRow, badge('Tin lẻ • Sách & Giáo trình', DS.infoBg, DS.info, null, 8));
  append(bRow, badge('CHỜ DUYỆT', DS.warningBg, DS.warningAmber, DS.warningBorder, 8));
  append(cInfo, bRow, { fillW: true });

  const gal = autoFrame('Gallery', { dir: 'HORIZONTAL', gap: 8 });
  for (let i = 1; i <= 3; i++) {
    const ph = autoFrame(`Img ${i}`, { dir: 'HORIZONTAL', mainSize: 'FIXED', crossSize: 'FIXED', w: 108, h: 82, r: 10, fills: solid(DS.surfaceVar), stroke: DS.outline, align: 'CENTER', justify: 'CENTER' });
    addTxt(ph, `Ảnh ${i}`, 11, DS.primary, 'Bold');
    append(gal, ph);
  }
  append(cInfo, gal, { fillW: true });
  addTxt(cInfo, 'Giáo trình Giải tích 1 & 2 - ĐH Bách khoa (Mới 95%)', 15.5, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(cInfo, '45.000đ (Giá cũ 85.000đ)', 16, DS.primary, 'Bold', { fillW: true });
  addTxt(cInfo, 'Điểm hẹn: Cổng A ĐHBK · 11:30 - 17:30', 12, DS.textSecondary, 'Regular', { fillW: true });
  append(body, cInfo, { fillW: true });

  const aiCard = card('AI Card', { p: 14, gap: 8 });
  addTxt(aiCard, 'ĐÁNH GIÁ TỰ ĐỘNG (AI MODERATION)', 11, DS.textTertiary, 'Bold');
  const aiBox = autoFrame('Box', { dir: 'VERTICAL', p: 10, r: 10, fills: solid(DS.primarySoft) });
  addTxt(aiBox, '✓ AI kiểm tra: Nội dung hợp lệ, không phát hiện từ khóa vi phạm.', 12, DS.primaryDark, 'Medium', { fillW: true });
  append(aiCard, aiBox, { fillW: true });
  append(body, aiCard, { fillW: true });

  const slCard = card('Seller Card', { p: 14, gap: 8 });
  addTxt(slCard, 'SINH VIÊN ĐĂNG BÀI • Quản lý SV ›', 11, DS.primary, 'Bold', { fillW: true });
  addTxt(slCard, 'Lê Văn Hải • 2415053122316 • Đã xác minh • 4.9★', 13, DS.textPrimary, 'Bold', { fillW: true });
  append(body, slCard, { fillW: true });

  append(s, body, { fillW: true });
  const sticky = autoFrame('Sticky Bottom', { dir: 'HORIZONTAL', p: 12, gap: 8, fills: solid(DS.surface), stroke: DS.outline, align: 'CENTER' });
  append(sticky, btn('Gỡ tin', DS.error, DS.white, null, 42, 10, 12.5));
  append(sticky, btn('Cần sửa', DS.surface, DS.warningAmber, DS.warningBorder, 42, 10, 12.5));
  append(sticky, btn('Duyệt lên sàn', DS.primary, DS.white, null, 42, 10, 12.5), { fillW: true, grow: 1 });
  append(s, sticky, { fillW: true });
  return s;
}

function buildScreen10_DetailCombo() {
  const s = phoneScreen('10. Chi tiết Kiểm duyệt Combo (Từng món)');
  append(s, adminHeader('Chi tiết kiểm duyệt', 'ADMIN PORTAL • #combo_ktx_4', 'Xem như SV'), { fillW: true });
  append(s, divider(), { fillW: true });

  const body = autoFrame('Body', { dir: 'VERTICAL', p: 16, gap: 12 });
  const cc = card('Combo Overview', { p: 14, gap: 8 });
  const bRow = autoFrame('Tags', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  append(bRow, badge('Combo (4 món)', DS.infoBg, DS.info, null, 8));
  append(bRow, badge('AI GẮN CỜ', DS.warningBg, DS.warningAmber, DS.warningBorder, 8));
  append(cc, bRow, { fillW: true });
  addTxt(cc, 'Combo góc học tập & đồ KTX 4 món', 15.5, DS.textPrimary, 'Bold', { fillW: true });
  addTxt(cc, '180.000đ • Tiết kiệm 28% (Giá lẻ ~250.000đ)', 14, DS.primary, 'Bold', { fillW: true });
  append(body, cc, { fillW: true });

  const listCard = card('DANH SÁCH MÓN TRONG COMBO', { p: 14, gap: 8 });
  addTxt(listCard, 'DANH SÁCH MÓN TRONG COMBO (4 MÓN)', 11, DS.textTertiary, 'Bold', { fillW: true });
  for (const [idx, title, cond, price, flagged] of [
    ['1', 'Giáo trình Giải tích 1 & 2', 'Khá', '~45.000đ', false],
    ['2', 'Đèn LED chống cận tích điện', 'Tốt', '~80.000đ', false],
    ['3', 'Bàn gấp chân gỗ KTX', 'Tốt', '~95.000đ', false],
    ['4', 'Ấm đun / Dao gọt KTX', 'Cần kiểm tra', '~30.000đ', true],
  ]) {
    const r = autoFrame(`Món ${idx}`, {
      dir: 'HORIZONTAL', p: 10, gap: 8, r: 8,
      fills: solid(flagged ? DS.warningBg : DS.surfaceVar),
      stroke: flagged ? DS.warningBorder : null, align: 'CENTER',
    });
    const col = autoFrame('Col', { dir: 'VERTICAL', gap: 1 });
    addTxt(col, `${idx}. ${title} (${cond})`, 12.5, flagged ? DS.warning : DS.textPrimary, 'Bold', { fillW: true });
    addTxt(col, `Ước tính: ${price}`, 11, DS.textSecondary, 'Regular');
    append(r, col, { fillW: true, grow: 1 });
    if (flagged) append(r, badge('Cờ AI', DS.errorBg, DS.error, DS.errorBorder, 6, 6, 2, 10));
    append(listCard, r, { fillW: true });
  }
  append(body, listCard, { fillW: true });

  const aiWarn = card('AI Warning', { p: 12, gap: 6, bg: DS.warningBg, stroke: DS.warningBorder });
  addTxt(aiWarn, '[!] Món 4 có từ khóa nhạy cảm quy chế KTX. Vui lòng yêu cầu bỏ bớt món trước khi duyệt combo.', 12, DS.warning, 'Bold', { fillW: true });
  append(body, aiWarn, { fillW: true });

  append(s, body, { fillW: true });
  const sticky = autoFrame('Sticky', { dir: 'HORIZONTAL', p: 12, gap: 8, fills: solid(DS.surface), stroke: DS.outline, align: 'CENTER' });
  append(sticky, btn('Gỡ combo', DS.error, DS.white, null, 42, 10, 12.5));
  append(sticky, btn('Yêu cầu sửa', DS.surface, DS.warningAmber, DS.warningBorder, 42, 10, 12.5));
  append(sticky, btn('Duyệt combo', DS.primary, DS.white, null, 42, 10, 12.5), { fillW: true, grow: 1 });
  append(s, sticky, { fillW: true });
  return s;
}

function buildScreen11_ReasonModals() {
  const s = phoneScreen('11. Hộp thoại Lý do Yêu cầu sửa / Gỡ tin');
  append(s, adminHeader('Chi tiết kiểm duyệt', 'Hộp thoại Lý do từ mẫu Room DB'), { fillW: true });
  append(s, divider(), { fillW: true });

  const body = autoFrame('Overlay Body', { dir: 'VERTICAL', p: 16, gap: 14, fills: solid('#E6EFE8') });

  // Modal 1: Revision Preset Selector
  const m1 = card('Dialog Yêu cầu chỉnh sửa', { p: 16, gap: 10, stroke: DS.warningBorder, shadow: true });
  append(m1, badge('MẪU LÝ DO TỪ ADMIN_REASON_TEMPLATES', DS.warningBg, DS.warningAmber, DS.warningBorder, 6, 8, 3, 10));
  addTxt(m1, 'Yêu cầu sinh viên chỉnh sửa tin', 15, DS.textPrimary, 'Bold', { fillW: true });
  for (const [lbl, checked] of [
    ['(●) Ảnh chụp sản phẩm bị mờ hoặc chưa rõ chi tiết.', true],
    ['( ) Sai danh mục hoặc thiếu mô tả tình trạng.', false],
    ['( ) Giá đăng chưa hợp lý (câu tương tác).', false],
  ]) {
    const r = autoFrame(lbl, { dir: 'HORIZONTAL', p: 9, r: 8, fills: solid(checked ? DS.warningBg : DS.surfaceVar) });
    addTxt(r, lbl, 12, checked ? DS.warning : DS.textSecondary, checked ? 'Bold' : 'Regular', { fillW: true });
    append(m1, r, { fillW: true });
  }
  const inp1 = autoFrame('Note Input', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.surfaceSlate), stroke: DS.outline });
  addTxt(inp1, 'Nhập ghi chú chi tiết gửi sang Thông báo SV...', 12, DS.textTertiary, 'Regular', { fillW: true });
  append(m1, inp1, { fillW: true });
  const a1 = autoFrame('Btns', { dir: 'HORIZONTAL', gap: 8, justify: 'MAX' });
  append(a1, btn('Hủy', DS.surface, DS.textPrimary, DS.outline, 36, 8, 12));
  append(a1, btn('Gửi yêu cầu sửa', DS.warningAmber, DS.white, null, 36, 8, 12));
  append(m1, a1, { fillW: true });
  append(body, m1, { fillW: true });

  // Modal 2: Confirm Removal + Warning
  const m2 = card('Dialog Gỡ bài & Cảnh cáo', { p: 16, gap: 10, stroke: DS.errorBorder, shadow: true });
  addTxt(m2, 'Gỡ bài & Cảnh báo tài khoản', 15, DS.errorDark, 'Bold', { fillW: true });
  addTxt(m2, 'Tin chuyển sang REMOVED, trừ 1 điểm uy tín, tự động ghi Audit Log & gửi thông báo cho sinh viên.', 12, DS.textSecondary, 'Regular', { fillW: true });
  const a2 = autoFrame('Btns', { dir: 'HORIZONTAL', gap: 8, justify: 'MAX' });
  append(a2, btn('Hủy', DS.surface, DS.textPrimary, DS.outline, 36, 8, 12));
  append(a2, btn('Xác nhận gỡ tin', DS.error, DS.white, null, 36, 8, 12));
  append(m2, a2, { fillW: true });
  append(body, m2, { fillW: true });

  append(s, body, { fillW: true });
  return s;
}

function buildScreen12_StudentFilterAndWarn() {
  const s = phoneScreen('12. Bộ lọc Trường, Từ chối & Cảnh báo SV');
  append(s, adminHeader('Quản lý sinh viên', 'Lọc theo Trường & Tài khoản bị cảnh cáo', 'Về Sinh viên', '≡'), { fillW: true });
  append(s, divider(), { fillW: true });

  const body = autoFrame('Body', { dir: 'VERTICAL', p: 16, gap: 14 });

  // Campus Picker Modal Card
  const campusDlg = card('Dialog Lọc Theo Trường ĐH', { p: 16, gap: 8, stroke: DS.primary, shadow: true });
  addTxt(campusDlg, 'Lọc sinh viên theo trường', 15, DS.textPrimary, 'Bold', { fillW: true });
  for (const [name, active] of [
    ['(●) Tất cả cơ sở ĐH Đà Nẵng (48 SV)', true],
    ['( ) ĐH Bách khoa – ĐH Đà Nẵng (18 SV)', false],
    ['( ) ĐH Sư phạm Kỹ thuật – UTE (14 SV)', false],
    ['( ) ĐH Kinh tế – DUE & VKU (16 SV)', false],
  ]) {
    const row = autoFrame(name, { dir: 'HORIZONTAL', p: 9, r: 8, fills: solid(active ? DS.primarySoft : DS.surfaceVar) });
    addTxt(row, name, 12.5, active ? DS.primaryDark : DS.textSecondary, active ? 'Bold' : 'Regular', { fillW: true });
    append(campusDlg, row, { fillW: true });
  }
  append(body, campusDlg, { fillW: true });

  // Penalized / Rejected Student State
  const rejCard = card('Penalized Student Card', { p: 14, gap: 10, stroke: DS.errorBorder });
  const rTop = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
  addTxt(rTop, 'Hoàng Văn Nam • MSSV: 102210305', 14, DS.textPrimary, 'Bold');
  append(rTop, badge('BỊ TỪ CHỐI / 2 CẢNH CÁO', DS.errorBg, DS.error, DS.errorBorder, 8));
  append(rejCard, rTop, { fillW: true });
  addTxt(rejCard, 'ĐH Bách khoa • K66 • Ảnh thẻ SV mờ, lóa sáng', 12, DS.textSecondary, 'Regular', { fillW: true });
  const rBox = autoFrame('Reason', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.errorBg) });
  addTxt(rBox, 'Lý do từ chối: Không đọc được MSSV mặt trước thẻ sinh viên.', 12, DS.error, 'Bold', { fillW: true });
  append(rejCard, rBox, { fillW: true });
  const rBtns = autoFrame('Acts', { dir: 'HORIZONTAL', gap: 8 });
  append(rBtns, btn('Gửi cảnh báo', DS.surface, DS.error, DS.errorBorder, 38, 10, 12), { fillW: true, grow: 1 });
  append(rBtns, btn('Gỡ cảnh cáo & Mở khóa', DS.primary, DS.white, null, 38, 10, 12), { fillW: true, grow: 1 });
  append(rejCard, rBtns, { fillW: true });
  append(body, rejCard, { fillW: true });

  append(s, body, { fillW: true });
  append(s, adminBottomNav(2), { fillW: true });
  return s;
}

function buildScreen13_AuditLog() {
  const s = phoneScreen('13. Nhật ký hoạt động (Audit Log)');
  append(s, adminHeader('Nhật ký hoạt động', 'ADMIN PORTAL • Audit Log Room DB'), { fillW: true });

  const kpis = autoFrame('3 KPI', { dir: 'HORIZONTAL', px: 16, pb: 10, gap: 6, fills: solid(DS.surface) });
  for (const [k, v, c] of [['TỔNG THAO TÁC', '12', DS.textPrimary], ['DUYỆT & SỬA', '9', DS.primary], ['GỠ & CẢNH BÁO', '3', DS.error]]) {
    const b = autoFrame(k, { dir: 'VERTICAL', py: 9, r: 10, gap: 2, fills: solid(DS.surfaceVar), align: 'CENTER' });
    addTxt(b, k, 10, DS.textSecondary, 'Bold');
    addTxt(b, v, 18, c, 'Bold');
    append(kpis, b, { fillW: true, grow: 1 });
  }
  append(s, kpis, { fillW: true });

  const tb = autoFrame('Toolbar', { dir: 'VERTICAL', px: 16, pb: 8, gap: 8, fills: solid(DS.surface) });
  append(tb, searchBar('Tìm theo tên bài, sinh viên, người xử lý...'), { fillW: true });
  append(tb, chipRow([['Tất cả', true], ['Bài & Combo', false], ['Thẻ Sinh viên', false], ['Vi phạm & Hệ thống', false]]), { fillW: true });
  append(s, tb, { fillW: true });
  append(s, divider(), { fillW: true });

  const feed = autoFrame('Audit Feed', { dir: 'VERTICAL', p: 16, gap: 10 });
  const items = [
    ['DUYỆT TIN ĐĂNG', DS.primary, DS.primarySoft, null, '16:01', 'Giáo trình Giải tích 1 & 2 - ĐH Bách khoa', 'Duyệt hiển thị lên sàn sau kiểm tra AI hợp lệ.', 'Ban Quản Trị UniTrade (SUPER_ADMIN)'],
    ['YÊU CẦU SỬA', DS.warning, DS.warningBg, DS.warningBorder, '15:22', 'Combo phòng trọ KTX (4 món)', 'Yêu cầu bổ sung ảnh thật mặt bàn gấp & đèn LED.', 'Nguyễn Minh Tuấn (MOD_LISTING)'],
    ['DUYỆT THẺ SV', DS.primary, DS.primarySoft, null, '14:15', 'Lê Minh Anh (MSSV: 102220188)', 'Khớp thẻ sinh viên chính chủ ĐH Bách khoa, cấp tick xanh.', 'Trần Thảo Vy (MOD_STUDENT)'],
    ['GỠ VI PHẠM', DS.error, DS.errorBg, DS.errorBorder, '12:08', 'Bán phao thi Giải tích 1 photo sẵn', 'Gỡ bài đăng vi phạm quy chế học vụ & +1 cảnh cáo.', 'Ban Quản Trị UniTrade (SUPER_ADMIN)'],
  ];
  for (const [tag, col, bg, strk, time, title, note, actor] of items) {
    const c = card(`Log: ${title}`, { p: 12, gap: 6 });
    const top = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
    append(top, badge(tag, bg, col, strk, 8, 8, 3, 10));
    addTxt(top, time, 11, DS.textTertiary, 'Regular');
    append(c, top, { fillW: true });
    addTxt(c, title, 13.5, DS.textPrimary, 'Bold', { fillW: true });
    addTxt(c, note, 12, DS.textSecondary, 'Regular', { fillW: true });
    addTxt(c, `Thực hiện bởi: ${actor}`, 11, DS.textTertiary, 'Medium', { fillW: true });
    append(feed, c, { fillW: true });
  }
  append(s, feed, { fillW: true });
  return s;
}

function buildScreen14_ReasonTemplates() {
  const s = phoneScreen('14. Mẫu lý do kiểm duyệt & từ chối');
  append(s, adminHeader('Mẫu lý do kiểm duyệt', 'ADMIN PORTAL • Chuẩn hóa phản hồi', '+ Thêm mẫu'), { fillW: true });

  const tb = autoFrame('Toolbar', { dir: 'VERTICAL', px: 16, pb: 8, fills: solid(DS.surface) });
  append(tb, chipRow([['Tất cả mẫu', true], ['Yêu cầu sửa tin', false], ['Gỡ vi phạm', false], ['Từ chối thẻ SV', false]]), { fillW: true });
  append(s, tb, { fillW: true });
  append(s, divider(), { fillW: true });

  const feed = autoFrame('Templates Feed', { dir: 'VERTICAL', p: 16, gap: 10 });
  const tpls = [
    ['YÊU CẦU SỬA TIN', DS.warning, DS.warningBg, DS.warningBorder, 'Đã dùng 14 lượt', 'Ảnh sản phẩm mờ hoặc thiếu góc chụp', 'Ảnh đăng tải hiện bị mờ/thiếu góc chụp thực tế. Vui lòng chụp lại rõ nét tối thiểu 2 góc.'],
    ['GỠ TIN VI PHẠM', DS.error, DS.errorBg, DS.errorBorder, 'Đã dùng 5 lượt', 'Tài liệu thi cử / đề thi cấm lưu hành', 'Nội dung liên quan đến đề thi, phao thi vi phạm quy chế học vụ nhà trường.'],
    ['TỪ CHỐI THẺ SV', DS.info, DS.infoBg, null, 'Đã dùng 11 lượt', 'Ảnh thẻ SV mờ, lóa sáng không đọc được MSSV', 'Ảnh chụp thẻ sinh viên bị lóa sáng. Vui lòng chụp lại dưới ánh sáng rõ nét.'],
  ];
  for (const [cat, col, bg, strk, used, title, body] of tpls) {
    const c = card(`Tpl: ${title}`, { p: 14, gap: 8 });
    const top = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
    append(top, badge(cat, bg, col, strk, 8, 8, 4, 10));
    addTxt(top, used, 11, DS.textTertiary, 'Regular');
    append(c, top, { fillW: true });
    addTxt(c, title, 14, DS.textPrimary, 'Bold', { fillW: true });
    const box = autoFrame('Body', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.surfaceVar) });
    addTxt(box, body, 12, DS.textSecondary, 'Regular', { fillW: true });
    append(c, box, { fillW: true });
    const btns = autoFrame('Acts', { dir: 'HORIZONTAL', gap: 8 });
    append(btns, btn('Sao chép', DS.surface, DS.textPrimary, DS.outline, 36, 10, 12), { fillW: true, grow: 1 });
    append(btns, btn('Sửa', DS.surface, DS.textPrimary, DS.outline, 36, 10, 12), { fillW: true, grow: 1 });
    append(btns, btn('Xóa', DS.surface, DS.error, DS.outline, 36, 10, 12), { fillW: true, grow: 1 });
    append(c, btns, { fillW: true });
    append(feed, c, { fillW: true });
  }
  append(s, feed, { fillW: true });
  return s;
}

function buildScreen15_RolePermissions() {
  const s = phoneScreen('15. Phân quyền Quản trị & CTV Campus');
  append(s, adminHeader('Phân quyền Quản trị', 'ADMIN PORTAL • QTV & CTV Campus', '+ Thêm CTV'), { fillW: true });
  append(s, divider(), { fillW: true });

  const body = autoFrame('Body', { dir: 'VERTICAL', p: 16, gap: 12 });
  const sum = autoFrame('Summary', { dir: 'VERTICAL', p: 10, r: 8, fills: solid(DS.primarySoft) });
  addTxt(sum, 'Tổng 4 tài khoản quản trị & CTV Campus (3 đang hoạt động)', 12, DS.primary, 'Bold', { fillW: true });
  append(body, sum, { fillW: true });

  function modCard(name, meta, roleTag, isSuper, perms) {
    const c = card(`Mod: ${name}`, { p: 14, gap: 8 });
    const top = autoFrame('Top', { dir: 'HORIZONTAL', gap: 8, align: 'CENTER' });
    const col = autoFrame('Info', { dir: 'VERTICAL', gap: 2 });
    addTxt(col, name, 14.5, DS.textPrimary, 'Bold', { fillW: true });
    addTxt(col, meta, 11.5, DS.textSecondary, 'Regular', { fillW: true });
    append(top, col, { fillW: true, grow: 1 });
    append(top, badge(roleTag, isSuper ? DS.primarySoft : DS.infoBg, isSuper ? DS.primary : DS.info, null, 8));
    append(c, top, { fillW: true });
    for (const [pLabel, on] of perms) {
      const r = autoFrame(pLabel, { dir: 'HORIZONTAL', p: 9, r: 8, fills: solid(DS.surfaceVar), align: 'CENTER', gap: 8 });
      addTxt(r, pLabel, 12, DS.textPrimary, 'Medium', { fillW: true, grow: 1 });
      append(r, toggleSwitch(on));
      append(c, r, { fillW: true });
    }
    return c;
  }

  append(body, modCard('Ban Quản Trị UniTrade', 'admin@ute.udn.vn • ĐH SPKT', 'SUPER ADMIN', true, [
    ['Trạng thái kích hoạt tài khoản', true],
    ['Duyệt tin đăng, Combo & Nhu cầu', true],
    ['Duyệt thẻ Sinh viên & Cảnh cáo', true],
    ['Cấu hình AI & Quản lý DB', true],
  ]), { fillW: true });

  append(body, modCard('Nguyễn Minh Tuấn', 'tuan.bk@dut.udn.vn • ĐH Bách khoa', 'CTV BÀI ĐĂNG', false, [
    ['Trạng thái kích hoạt tài khoản', true],
    ['Duyệt tin đăng, Combo & Nhu cầu', true],
    ['Duyệt thẻ Sinh viên & Cảnh cáo', true],
    ['Gỡ vi phạm & Chốt tố cáo', false],
  ]), { fillW: true });

  append(s, body, { fillW: true });
  return s;
}

function buildScreen16_CampusAnalyticsAndEmpty() {
  const s = phoneScreen('16. Thống kê Campus & Trạng thái Rỗng');
  append(s, adminHeader('Thống kê theo Campus', 'ADMIN PORTAL • Trường & Danh mục'), { fillW: true });
  append(s, divider(), { fillW: true });

  const body = autoFrame('Body', { dir: 'VERTICAL', p: 16, gap: 12 });

  const kpis = autoFrame('Top 3', { dir: 'HORIZONTAL', gap: 6 });
  for (const [k, v, c] of [['SINH VIÊN', '48', DS.textPrimary], ['ĐANG HIỂN THỊ', '19', DS.primary], ['CHỜ DUYỆT', '9', DS.warning]]) {
    const b = card(k, { p: 10, gap: 2, r: 12 });
    b.counterAxisAlignItems = 'CENTER';
    addTxt(b, k, 10, DS.textSecondary, 'Bold');
    addTxt(b, v, 18, c, 'Bold');
    append(kpis, b, { fillW: true, grow: 1 });
  }
  append(body, kpis, { fillW: true });

  const cCard = card('Campus Breakdown', { p: 14, gap: 10 });
  addTxt(cCard, 'Phân bổ theo Trường & Ký túc xá', 14.5, DS.textPrimary, 'Bold');
  for (const [name, ratio, sv, fillPx] of [
    ['ĐH Bách khoa – ĐH Đà Nẵng', '9 đang bán • 3 chờ', '16/18 SV đã xác minh', 250],
    ['KTX Khu A & Khu B – ĐHQG', '5 đang bán • 3 chờ', '12/13 SV đã xác minh', 180],
    ['ĐH Sư phạm Kỹ thuật (UTE)', '4 đang bán • 2 chờ', '11/11 SV đã xác minh', 140],
    ['ĐH Kinh tế & VKU', '3 đang bán • 1 chờ', '7/6 SV đã xác minh', 100],
  ]) {
    const box = autoFrame(name, { dir: 'VERTICAL', p: 10, gap: 6, r: 10, fills: solid(DS.surfaceVar) });
    const top = autoFrame('Top', { dir: 'HORIZONTAL', justify: 'SPACE_BETWEEN', align: 'CENTER' });
    addTxt(top, name, 12.5, DS.textPrimary, 'Bold', { fillW: true, grow: 1 });
    addTxt(top, ratio, 11.5, DS.primary, 'Bold');
    append(box, top, { fillW: true });
    const barBg = autoFrame('Progress Bg', { dir: 'HORIZONTAL', crossSize: 'FIXED', h: 8, r: 4, fills: solid(DS.outline), clip: true });
    append(barBg, rectBox('Fill', fillPx, 8, DS.primary, 4));
    append(box, barBg, { fillW: true });
    addTxt(box, sv, 11, DS.textSecondary, 'Regular', { fillW: true });
    append(cCard, box, { fillW: true });
  }
  append(body, cCard, { fillW: true });

  // Empty State Preview Card
  addTxt(body, 'TRẠNG THÁI RỖNG KHI HOÀN TẤT CA TRỰC', 11, DS.textTertiary, 'Bold', { fillW: true });
  const emptyCard = card('Empty Moderation State', { p: 20, gap: 8, bg: DS.surfaceVar, stroke: DS.outline });
  emptyCard.counterAxisAlignItems = 'CENTER';
  append(emptyCard, badge('✓ ĐÃ XỬ LÝ SẠCH', DS.primarySoft, DS.primaryDark, null, 8, 12, 5, 11));
  addTxt(emptyCard, 'Hàng đợi kiểm duyệt đang sạch!', 15, DS.textPrimary, 'Bold', { align: 'CENTER' });
  addTxt(emptyCard, 'Tất cả bài đăng, combo, tố cáo và thẻ SV đã được xử lý và đồng bộ về giao diện Sinh viên.', 12, DS.textSecondary, 'Regular', { fillW: true, align: 'CENTER' });
  append(body, emptyCard, { fillW: true });

  append(s, body, { fillW: true });
  return s;
}

// ============================================================================
// MAIN EXECUTION: XEP 16 MAN HINH THANH 2 HANG DEP MAT
// ============================================================================
await initFonts();

const existing = figma.currentPage.children.filter(n => n.type === 'FRAME' || n.type === 'SECTION');
let startX = 0;
let startY = 0;
if (existing.length > 0) {
  startX = Math.round(Math.min(...existing.map(n => n.x)));
  startY = Math.round(Math.max(...existing.map(n => n.y + n.height)) + 280);
}

function makeRowBanner(title, subtitle, x, y) {
  const b = autoFrame(title, { dir: 'VERTICAL', p: 20, gap: 6, r: 14, fills: solid(DS.primaryDark) });
  addTxt(b, title, 22, DS.white, 'Bold');
  addTxt(b, subtitle, 13.5, DS.primaryContainer, 'Medium');
  b.x = x;
  b.y = y;
  figma.currentPage.appendChild(b);
  return b;
}

// --- HANG 1 ---
const banner1 = makeRowBanner(
  'HÀNG 1: LUỒNG CỔNG QUẢN TRỊ CHÍNH (8 MÀN HÌNH)',
  'Đồng bộ 100% App Android • Bảng màu Sinh viên (#F2FCF4 / #FFFFFF / #006C4A) • Chữ nhật bo góc 8dp–14dp',
  startX,
  startY
);

const row1Builders = [
  buildScreen01_StudentSwitch,
  buildScreen02_Dashboard,
  buildScreen03_ListingModeration,
  buildScreen04_ComboModeration,
  buildScreen05_DemandModeration,
  buildScreen06_StudentManagement,
  buildScreen07_ReportsAndAppeals,
  buildScreen08_SystemSettings,
];

const row1Y = startY + Math.max(Math.round(banner1.height), 110) + 64;
const allCreated = [banner1];
const row1Frames = [];
let curX = startX;

for (const fn of row1Builders) {
  const f = fn();
  f.x = curX;
  f.y = row1Y;
  figma.currentPage.appendChild(f);
  allCreated.push(f);
  row1Frames.push(f);
  curX += Math.round(f.width) + 48;
}

// --- HANG 2 ---
const row1Bottom = Math.max(...row1Frames.map(f => f.y + f.height));
const row2BannerY = Math.round(row1Bottom + 140);
const banner2 = makeRowBanner(
  'HÀNG 2: CHI TIẾT KIỂM DUYỆT, HỘP THOẠI & QUẢN TRỊ CHUYÊN SÂU (8 MÀN HÌNH)',
  'Chi tiết tin/combo · Modal lý do Room DB · Bộ lọc trường & Cảnh báo SV · Audit Log · Mẫu lý do · Phân quyền CTV · Thống kê Campus',
  startX,
  row2BannerY
);
allCreated.push(banner2);

const row2Builders = [
  buildScreen09_DetailSingle,
  buildScreen10_DetailCombo,
  buildScreen11_ReasonModals,
  buildScreen12_StudentFilterAndWarn,
  buildScreen13_AuditLog,
  buildScreen14_ReasonTemplates,
  buildScreen15_RolePermissions,
  buildScreen16_CampusAnalyticsAndEmpty,
];

const row2Y = row2BannerY + Math.max(Math.round(banner2.height), 110) + 64;
curX = startX;

for (const fn of row2Builders) {
  const f = fn();
  f.x = curX;
  f.y = row2Y;
  figma.currentPage.appendChild(f);
  allCreated.push(f);
  curX += Math.round(f.width) + 48;
}

figma.currentPage.selection = allCreated;
figma.viewport.scrollAndZoomIntoView(allCreated);
figma.notify('✓ Đã tạo trọn bộ 16 màn hình UniTrade Admin (2 hàng x 8 màn) đồng bộ Android!', { timeout: 5000 });
