<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>${title}</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/bootstrap.min.css"/>
        <script src="${pageContext.request.contextPath}/assets/js/bootstrap.bundle.min.js"></script>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&family=Playfair+Display:wght@700;800&display=swap" rel="stylesheet">
        <style>
            :root {
                --bepviet: #e07b39; --bepviet-dark: #c96a2e;
                --bv-bg: #211b16; --bv-surface: #2b251f; --bv-border: rgba(245,239,230,.12);
                --bv-cream: #f5efe6; --bv-muted: #b3a393;
            }
            body { background-color: var(--bv-bg); color: var(--bv-cream); font-family: 'Be Vietnam Pro', system-ui, -apple-system, 'Segoe UI', sans-serif; }
            h1, h2, h3 { font-family: 'Playfair Display', Georgia, 'Times New Roman', serif; }
            a { color: var(--bepviet); }
            a:hover { color: var(--bepviet-dark); }
            .text-muted { color: var(--bv-muted) !important; }
            .form-text { color: var(--bv-muted) !important; }
            /* nut bam */
            .btn-bepviet { background-color: var(--bepviet); border-color: var(--bepviet); color: #fff; }
            .btn-bepviet:hover, .btn-bepviet:focus { background-color: var(--bepviet-dark); border-color: var(--bepviet-dark); color: #fff; }
            .btn-outline-bepviet { color: var(--bepviet); border-color: var(--bepviet); }
            .btn-outline-bepviet:hover { background-color: var(--bepviet); border-color: var(--bepviet); color: #fff; }
            .badge-bepviet { background-color: var(--bepviet); color: #fff; }
            /* thanh dieu huong */
            .bv-navbar { background-color: var(--bv-bg); border-bottom: 1px solid var(--bv-border); }
            .bv-navbar .nav-link { color: var(--bv-cream); font-weight: 500; }
            .bv-navbar .nav-link:hover, .bv-navbar .nav-link:focus { color: var(--bepviet); }
            .bv-navbar .nav-link.active { background-color: var(--bepviet); color: #fff !important; border-radius: 999px; padding-left: 1rem; padding-right: 1rem; }
            .bv-logo-dot { width: 44px; height: 44px; border-radius: 50%; background-color: var(--bepviet); display: inline-flex; align-items: center; justify-content: center; font-size: 1.4rem; flex-shrink: 0; }
            .bv-brand-sub { font-size: .65rem; letter-spacing: .18em; color: var(--bv-muted); }
            .bv-navbar .dropdown-menu { background-color: var(--bv-surface); border-color: var(--bv-border); }
            .bv-navbar .dropdown-item { color: var(--bv-cream); }
            .bv-navbar .dropdown-item:hover, .bv-navbar .dropdown-item:focus { background-color: rgba(224,123,57,.2); color: var(--bv-cream); }
            /* o tim kiem */
            .bv-search .form-control { background-color: var(--bv-surface); border-color: #453a30; color: var(--bv-cream); border-radius: 999px; padding: .6rem 1.2rem; }
            .bv-search .form-control::placeholder { color: var(--bv-muted); }
            .bv-search .form-control:focus { background-color: var(--bv-surface); color: var(--bv-cream); border-color: var(--bepviet); box-shadow: 0 0 0 .25rem rgba(224,123,57,.25); }
            .btn-bv-search { background-color: var(--bv-cream); color: #211b16; border-radius: 999px; font-weight: 600; padding: .6rem 1.6rem; border: none; }
            .btn-bv-search:hover { background-color: #fff; color: #211b16; }
            /* banner anh */
            .bv-hero { position: relative; border-radius: 16px; overflow: hidden; min-height: 340px; background-size: cover; background-position: center; }
            .bv-hero::before { content: ""; position: absolute; inset: 0; background: linear-gradient(90deg, rgba(20,14,10,.88) 0%, rgba(20,14,10,.55) 45%, rgba(20,14,10,.15) 100%); }
            .bv-hero-content { position: relative; z-index: 1; max-width: 560px; }
            .bv-eyebrow { color: var(--bepviet); letter-spacing: .22em; font-size: .8rem; font-weight: 700; text-transform: uppercase; }
            /* tieu de muc */
            .bv-section-head { display: flex; align-items: baseline; gap: .75rem; }
            .bv-section-head h3 { color: var(--bv-cream); margin: 0; }
            .bv-section-head .count { color: var(--bv-muted); white-space: nowrap; }
            .bv-section-head .rule { flex: 1; border-top: 1px solid var(--bv-border); transform: translateY(-4px); }
            /* the mon an */
            .recipe-card { background-color: var(--bv-surface); border: 1px solid var(--bv-border); border-radius: 16px; overflow: hidden; transition: transform .2s ease, box-shadow .2s ease; }
            .recipe-card:hover { transform: translateY(-4px); box-shadow: 0 .5rem 1.5rem rgba(0,0,0,.45) !important; }
            .recipe-card .card-body { background-color: var(--bv-surface); }
            .recipe-card .card-title { color: var(--bv-cream); }
            .recipe-card .card-text { color: var(--bv-muted); }
            .recipe-card .card-footer { background-color: transparent; border-top: 1px solid var(--bv-border); }
            .bv-diff { position: absolute; top: .75rem; left: .75rem; z-index: 2; font-size: .8rem; font-weight: 600; padding: .25rem .6rem; border-radius: 999px; }
            .bv-diff-de { background-color: #43a047; color: #fff; }
            .bv-diff-tb { background-color: #f0a500; color: #211b16; }
            .bv-diff-kho { background-color: #e74c3c; color: #fff; }
            .fav-btn.active { background-color: var(--bepviet); border-color: var(--bepviet); color: #fff; }
            /* form (dang nhap) */
            .form-control { background-color: var(--bv-surface); border-color: #453a30; color: var(--bv-cream); }
            .form-control:focus { background-color: var(--bv-surface); color: var(--bv-cream); border-color: var(--bepviet); box-shadow: 0 0 0 .25rem rgba(224,123,57,.25); }
            .form-control::placeholder { color: var(--bv-muted); }
            .form-check-label { color: var(--bv-cream); }
            /* trang chi tiet */
            .breadcrumb-item a { color: var(--bepviet); }
            .breadcrumb-item.active { color: var(--bv-muted); }
            .breadcrumb-item + .breadcrumb-item::before { color: var(--bv-muted); }
            .list-group-item { background-color: var(--bv-surface); color: var(--bv-cream); border-color: var(--bv-border); }
            /* anh mon an trang chi tiet: anh goc hien day du (contain) tren nen mo
               lay tu chinh anh do (blur) — khong cat mat mon an, khung van cao co dinh */
            .bv-detail-wrap { position: relative; height: 420px; overflow: hidden; border-radius: 12px; background-color: var(--bv-surface); }
            .bv-detail-bg { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; filter: blur(24px) brightness(.65); transform: scale(1.15); }
            .bv-detail-img { position: relative; z-index: 1; width: 100%; height: 100%; object-fit: contain; }
            /* nguyen lieu: dau cham cam */
            .bv-ing-list .list-group-item { display: flex; align-items: baseline; gap: .6rem; }
            .bv-ing-list .list-group-item::before { content: ""; flex: 0 0 .5rem; width: .5rem; height: .5rem; border-radius: 50%; background-color: var(--bepviet); transform: translateY(-1px); }
            /* cac buoc thuc hien: timeline so tron noi bang duong ke */
            .bv-steps { list-style: none; padding: 0; margin: 0; }
            .bv-step { display: flex; gap: 1rem; padding: 0 0 1.3rem 0; position: relative; }
            .bv-step::before { content: ""; position: absolute; left: 1.25rem; top: 2.6rem; bottom: .1rem; width: 2px; background-color: var(--bv-border); }
            .bv-step:last-child::before { display: none; }
            .bv-step-num { flex: 0 0 2.8rem; width: 2.8rem; height: 2.8rem; border-radius: 50%; background-color: var(--bepviet); color: #fff; display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 1.2rem; position: relative; z-index: 1; }
            .bv-step-text { flex: 1; padding-top: .55rem; line-height: 1.7; font-size: 1.05rem; }
            /* chan trang */
            .bv-footer { background-color: #171310; }
            .bv-footer a { color: var(--bv-cream); text-decoration: none; }
            .bv-footer a:hover { color: var(--bepviet); }
            .bv-footer hr { background-color: var(--bepviet); }
            .bv-toast { background-color: var(--bv-surface); color: var(--bv-cream); }
            .bv-toast .toast-header { background-color: var(--bv-surface); color: var(--bv-cream); border-bottom: 1px solid var(--bv-border); }
            /* chatbot: nut tron + khung chat noi goc phai duoi */
            .bv-chat-fab { position: fixed; right: 1.25rem; bottom: 1.25rem; z-index: 1050; width: 3.5rem; height: 3.5rem; border-radius: 50%; border: none; background-color: var(--bepviet); color: #fff; font-size: 1.5rem; box-shadow: 0 .5rem 1.5rem rgba(0,0,0,.45); cursor: pointer; }
            .bv-chat-fab:hover { background-color: var(--bepviet-dark); }
            .bv-chat-panel { position: fixed; right: 1.25rem; bottom: 5.25rem; z-index: 1050; width: 340px; max-width: calc(100vw - 2.5rem); height: 440px; max-height: calc(100vh - 7rem); background-color: var(--bv-surface); border: 1px solid var(--bv-border); border-radius: 16px; box-shadow: 0 1rem 3rem rgba(0,0,0,.5); display: flex; flex-direction: column; overflow: hidden; }
            .bv-chat-head { display: flex; align-items: center; justify-content: space-between; padding: .8rem 1rem; background-color: var(--bepviet); color: #fff; }
            .bv-chat-close { background: none; border: none; color: #fff; font-size: 1.1rem; cursor: pointer; }
            .bv-chat-body { flex: 1; overflow-y: auto; padding: 1rem; display: flex; flex-direction: column; gap: .6rem; }
            .bv-chat-msg { padding: .6rem .8rem; border-radius: 12px; line-height: 1.5; max-width: 92%; }
            .bv-chat-msg a { color: var(--bepviet); }
            .bv-chat-bot { background-color: var(--bv-bg); color: var(--bv-cream); align-self: flex-start; }
            .bv-chat-user { background-color: var(--bepviet); color: #fff; align-self: flex-end; }
            .bv-chat-input { display: flex; gap: .5rem; padding: .7rem; border-top: 1px solid var(--bv-border); }
            .bv-chat-input input { flex: 1; min-width: 0; background-color: var(--bv-bg); border: 1px solid #453a30; color: var(--bv-cream); border-radius: 999px; padding: .5rem .9rem; }
            .bv-chat-input input:focus { outline: none; border-color: var(--bepviet); }
            .bv-chat-input button { background-color: var(--bepviet); color: #fff; border: none; border-radius: 999px; padding: .5rem 1rem; font-weight: 600; cursor: pointer; }
            .bv-chat-input button:hover { background-color: var(--bepviet-dark); }
        </style>
    </head>
    <body>
