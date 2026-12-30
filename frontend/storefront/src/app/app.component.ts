import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, DestroyRef, ElementRef, ViewChild, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Subject, catchError, map, of, startWith, switchMap, timer } from 'rxjs';
import { CatalogApiService } from './catalog-api.service';
import { CatalogBook, CatalogPage, CatalogQuery } from './catalog.models';

type CatalogResult = { page: CatalogPage; error: string | null };

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="page-shell">
      <header class="topbar">
        <a class="brand" href="#top" aria-label="FatecBookStore, início">
          <span class="brand-mark" aria-hidden="true">F</span>
          <span>Fatec<span class="brand-light">BookStore</span></span>
        </a>
        <span class="topbar-note">Uma boa história começa por aqui</span>
        <a class="catalog-link" href="#catalogo">Explorar catálogo <span aria-hidden="true">↓</span></a>
      </header>

      <main id="top">
        <section class="hero" aria-labelledby="hero-title">
          <div class="hero-copy">
            <p class="eyebrow"><span class="eyebrow-dot"></span> SUA PRÓXIMA LEITURA</p>
            <h1 id="hero-title">Histórias que<br><em>ficam com você.</em></h1>
            <p class="hero-description">Explore uma seleção de livros para aprender, imaginar e descobrir novas ideias.</p>
            <a class="hero-cta" href="#catalogo">Encontrar meu próximo livro <span aria-hidden="true">↗</span></a>
          </div>
          <div class="hero-art" aria-hidden="true">
            <div class="sun"></div>
            <div class="art-book art-book-back"><span>IDEIAS<br>EM MOVIMENTO</span></div>
            <div class="art-book art-book-front"><span>O PRAZER<br>DE DESCOBRIR</span><small>FATECBOOKSTORE</small></div>
            <span class="art-spark spark-one">✳</span>
            <span class="art-spark spark-two">✦</span>
            <span class="art-caption">LEIA. IMAGINE. RECOMECE.</span>
          </div>
        </section>

        <section class="catalog-section" id="catalogo" aria-labelledby="catalog-title">
          <div class="section-heading">
            <div>
              <p class="eyebrow">A ESTANTE DIGITAL</p>
              <h2 id="catalog-title">Encontre seu livro</h2>
              <p class="section-subtitle">Busque pelo título, autor, editora ou ISBN.</p>
            </div>
            <div class="catalog-count" *ngIf="books.length > 0 || hasLoaded || (!loading && !errorMessage)">
              <strong>{{ totalElements }}</strong>
              <span>{{ loading ? 'atualizando…' : (totalElements === 1 ? 'livro encontrado' : 'livros encontrados') }}</span>
            </div>
          </div>

          <form class="filters" role="search" (submit)="$event.preventDefault()">
            <label class="search-box">
              <span class="search-icon" aria-hidden="true">⌕</span>
              <span class="sr-only">Buscar no catálogo</span>
              <input
                type="search"
                name="search"
                autocomplete="off"
                placeholder="Ex.: Java, Ana Silva, ISBN..."
                [value]="searchText"
                (input)="onSearchInput($event)"
              >
              <button class="clear-search" type="button" *ngIf="searchText" (click)="clearSearch()" aria-label="Limpar busca">×</button>
            </label>
            <label class="category-filter">
              <span>Categoria</span>
              <select [value]="selectedCategory" (change)="onCategoryChange($event)" aria-label="Filtrar por categoria">
                <option value="">Todas</option>
                <option value="Programacao">Programação</option>
                <option value="Ficcao">Ficção</option>
              </select>
            </label>
            <label class="page-size-filter">
              <span>Por página</span>
              <select [value]="pageSize" (change)="onPageSizeChange($event)" aria-label="Quantidade de livros por página">
                <option [value]="2">2</option>
                <option [value]="4">4</option>
                <option [value]="8">8</option>
              </select>
            </label>
          </form>

          <div class="status-line" aria-live="polite" *ngIf="loading && books.length === 0 && !hasLoaded">
            <span class="spinner" aria-hidden="true"></span> Carregando livros…
          </div>

          <div class="refresh-status" aria-live="polite">
            <span *ngIf="loading && hasLoaded"><span class="spinner small" aria-hidden="true"></span> Atualizando resultados…</span>
          </div>

          <div class="error-panel" role="alert" *ngIf="!loading && errorMessage && books.length === 0">
            <span class="error-icon" aria-hidden="true">!</span>
            <div><strong>Não foi possível carregar o catálogo.</strong><p>{{ errorMessage }}</p></div>
            <button type="button" class="retry-button" (click)="reload()">Tentar novamente</button>
          </div>

          <div class="refresh-error" role="alert" *ngIf="!loading && errorMessage && books.length > 0">
            <span>{{ errorMessage }}</span>
            <button type="button" class="text-button" (click)="reload()">Tentar novamente</button>
          </div>

          <ng-container *ngIf="hasLoaded || books.length > 0 || (!loading && !errorMessage)">
            <div #resultsStage class="results-stage" [class.is-empty]="books.length === 0" [attr.aria-busy]="loading" [style.min-height.px]="reservedResultsHeight">
              <div class="book-grid" *ngIf="books.length; else emptyState">
              <article class="book-card" [attr.data-book-id]="book.id" *ngFor="let book of books; let index = index; trackBy: trackBook">
                <div class="book-cover" [ngClass]="coverClass(index)" aria-hidden="true">
                  <span class="cover-kicker">{{ book.categoryNames[0] || 'LEITURA' }}</span>
                  <span class="cover-decoration"></span>
                  <strong>{{ book.title }}</strong>
                  <span class="cover-rule"></span>
                  <small>{{ book.author }}</small>
                  <span class="cover-imprint">FATECBOOKSTORE</span>
                </div>
                <div class="book-info">
                  <div class="book-categories">
                    <span class="category-chip" *ngFor="let category of book.categoryNames">{{ category }}</span>
                    <span class="availability" [class.unavailable]="!book.available">
                      <span class="availability-dot"></span>{{ book.available ? 'Disponível' : 'Indisponível' }}
                    </span>
                  </div>
                  <h3>{{ book.title }}</h3>
                  <p class="book-author">{{ book.author }} <span *ngIf="book.publisher">· {{ book.publisher }}</span></p>
                  <div class="price-row">
                    <div>
                      <span class="old-price" *ngIf="book.salePrice < book.listPrice">{{ book.listPrice | currency:'BRL':'symbol':'1.2-2':'pt-BR' }}</span>
                      <strong class="sale-price">{{ book.salePrice | currency:'BRL':'symbol':'1.2-2':'pt-BR' }}</strong>
                    </div>
                    <span class="stock-note">{{ book.stockQuantity > 0 ? book.stockQuantity + ' em estoque' : 'Consulte disponibilidade' }}</span>
                  </div>
                </div>
              </article>
            </div>

              <ng-template #emptyState>
                <div class="empty-state" *ngIf="!errorMessage">
                <span class="empty-icon" aria-hidden="true">⌕</span>
                <h3>Nenhum livro encontrado</h3>
                <p>{{ searchText || selectedCategory ? 'Tente ajustar sua busca ou escolha outra categoria.' : 'O catálogo ainda não tem livros disponíveis.' }}</p>
                  <button type="button" class="text-button" *ngIf="searchText || selectedCategory" (click)="clearFilters()">Limpar filtros</button>
                </div>
              </ng-template>

              <nav class="pagination" *ngIf="totalPages > 1" aria-label="Paginação do catálogo">
              <button type="button" class="page-button" (click)="goToPage(pageNumber - 1)" [disabled]="pageNumber === 0" aria-label="Página anterior">← <span>Anterior</span></button>
              <span class="page-indicator">Página <strong>{{ pageNumber + 1 }}</strong> de {{ totalPages }}</span>
                <button type="button" class="page-button next" (click)="goToPage(pageNumber + 1)" [disabled]="pageNumber + 1 >= totalPages"><span>Próxima</span> →</button>
              </nav>
            </div>
          </ng-container>
        </section>
      </main>

      <footer class="footer">
        <a class="brand footer-brand" href="#top"><span class="brand-mark" aria-hidden="true">F</span><span>Fatec<span class="brand-light">BookStore</span></span></a>
        <p>Feito para quem acredita no poder das histórias.</p>
        <span class="footer-note">Projeto educacional · catálogo demonstrativo</span>
      </footer>
    </div>
  `,
  styles: [`
    :host { display:block; color:#1d2926; font-family: Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif; }
    .page-shell { min-height:100vh; overflow:hidden; }
    .topbar { height:78px; max-width:1240px; margin:0 auto; padding:0 36px; display:flex; align-items:center; justify-content:space-between; border-bottom:1px solid #e8ece8; }
    .brand { display:inline-flex; align-items:center; gap:10px; color:#173c32; font-size:18px; font-weight:800; letter-spacing:-.7px; text-decoration:none; }
    .brand-mark { width:31px; height:31px; display:grid; place-items:center; border-radius:9px 9px 9px 3px; color:#fff; background:#1f5a49; font-family:Georgia,serif; font-size:21px; font-weight:700; }
    .brand-light { color:#5d6f68; font-weight:500; }
    .topbar-note { color:#7c8781; font-size:12px; letter-spacing:.02em; }
    .catalog-link { color:#245c4b; font-size:13px; font-weight:700; text-decoration:none; }
    .catalog-link span { margin-left:7px; }
    .hero { max-width:1240px; min-height:430px; margin:0 auto; padding:76px 7.1% 68px; display:grid; grid-template-columns:1.05fr .95fr; align-items:center; gap:34px; background:#f2f5ef; border-radius:0 0 28px 28px; }
    .eyebrow { margin:0 0 17px; color:#5b7669; font-size:10px; font-weight:800; letter-spacing:.17em; }
    .eyebrow-dot { display:inline-block; width:7px; height:7px; margin-right:8px; border-radius:50%; background:#d49159; vertical-align:1px; }
    h1 { margin:0; color:#1b342b; font-family:Georgia,"Times New Roman",serif; font-size:clamp(48px,6.2vw,78px); font-weight:500; letter-spacing:-3.8px; line-height:.99; }
    h1 em { color:#6a8b70; font-weight:400; }
    .hero-description { max-width:390px; margin:24px 0 27px; color:#68766f; font-size:15px; line-height:1.8; }
    .hero-cta { display:inline-flex; align-items:center; gap:20px; padding:13px 17px; border-radius:8px; color:white; background:#245c4b; font-size:12px; font-weight:700; text-decoration:none; transition:background .2s, transform .2s; }
    .hero-cta:hover { background:#194838; transform:translateY(-1px); }
    .hero-cta:focus-visible,.catalog-link:focus-visible,.brand:focus-visible,.page-button:focus-visible,.text-button:focus-visible,.retry-button:focus-visible,.clear-search:focus-visible { outline:3px solid #9fbfa7; outline-offset:3px; }
    .hero-cta span { font-size:16px; }
    .hero-art { position:relative; height:280px; display:flex; justify-content:center; align-items:center; }
    .sun { position:absolute; width:230px; height:230px; top:22px; left:50%; border-radius:50%; background:#dce7d7; transform:translateX(-50%); }
    .art-book { position:absolute; width:155px; height:218px; display:flex; flex-direction:column; justify-content:center; padding:18px; box-shadow:9px 10px 16px #354d3c24; }
    .art-book-back { left:calc(50% - 139px); top:54px; color:#f2e8d4; background:#c67852; transform:rotate(-10deg); }
    .art-book-back span { font:700 13px/1.5 Georgia,serif; letter-spacing:.08em; }
    .art-book-front { left:calc(50% - 20px); top:29px; color:#e9eddf; background:#315f50; transform:rotate(7deg); }
    .art-book-front::before { position:absolute; content:""; inset:10px; border:1px solid #ffffff69; }
    .art-book-front span { position:relative; font:500 17px/1.35 Georgia,serif; letter-spacing:.05em; }
    .art-book-front small { position:absolute; bottom:25px; font-size:7px; letter-spacing:.16em; }
    .art-spark { position:absolute; z-index:2; color:#cf885a; }
    .spark-one { top:22px; right:55px; font-size:28px; }
    .spark-two { bottom:35px; left:58px; font-size:20px; color:#6d8b6e; }
    .art-caption { position:absolute; bottom:2px; right:11%; color:#789082; font-size:8px; font-weight:700; letter-spacing:.2em; }
    .catalog-section { max-width:1160px; margin:0 auto; padding:76px 36px 84px; }
    .section-heading { display:flex; align-items:flex-end; justify-content:space-between; gap:24px; margin-bottom:28px; }
    .section-heading .eyebrow { margin-bottom:10px; }
    h2 { margin:0; color:#243b32; font-family:Georgia,"Times New Roman",serif; font-size:clamp(34px,4vw,46px); font-weight:500; letter-spacing:-1.4px; }
    .section-subtitle { margin:9px 0 0; color:#78847e; font-size:13px; }
    .catalog-count { display:flex; align-items:baseline; gap:8px; padding-bottom:5px; color:#839087; font-size:12px; }
    .catalog-count strong { color:#265b49; font-family:Georgia,serif; font-size:27px; font-weight:500; }
    .filters { display:flex; align-items:center; gap:12px; margin-bottom:30px; padding:12px; border:1px solid #e8ede8; border-radius:12px; background:#fbfcfa; }
    .search-box { min-width:220px; flex:1; height:44px; display:flex; align-items:center; gap:10px; padding:0 13px; border:1px solid #e8ece8; border-radius:8px; background:white; transition:border-color .16s ease, box-shadow .16s ease; }
    .search-icon { color:#668274; font-size:25px; line-height:1; transform:rotate(-20deg); }
    .search-box input { width:100%; min-width:0; border:0; outline:0; color:#253a31; background:transparent; font:inherit; font-size:12px; }
    .search-box input::placeholder { color:#a1aaa4; }
    .search-box:focus-within { border-color:#7da38b; box-shadow:0 0 0 3px #6e957e18; }
    .clear-search { width:25px; height:25px; border:0; border-radius:50%; color:#63746a; background:#eff3ef; font-size:18px; cursor:pointer; transition:color .16s ease, background-color .16s ease, transform .16s ease; }
    .clear-search:hover { color:#234d3d; background:#e1ebe2; transform:scale(1.05); }
    .category-filter,.page-size-filter { display:flex; align-items:center; gap:9px; padding:0 5px 0 10px; color:#849088; font-size:11px; white-space:nowrap; }
    .category-filter select,.page-size-filter select { min-width:88px; height:40px; padding:0 28px 0 10px; border:1px solid #e8ece8; border-radius:7px; outline:none; color:#32463c; background:#fff; font:inherit; font-size:12px; cursor:pointer; transition:border-color .16s ease, box-shadow .16s ease, background-color .16s ease; }
    .category-filter select:focus-visible,.page-size-filter select:focus-visible { border-color:#7da38b; box-shadow:0 0 0 3px #6e957e18; }
    .page-size-filter select { min-width:58px; }
    .status-line { min-height:180px; display:flex; align-items:center; justify-content:center; gap:10px; color:#718078; font-size:13px; }
    .refresh-status { min-height:22px; margin-top:-25px; margin-bottom:3px; display:flex; align-items:center; justify-content:flex-end; color:#718078; font-size:11px; }
    .refresh-status > span { display:inline-flex; align-items:center; gap:7px; }
    .spinner { width:18px; height:18px; border:2px solid #dce6de; border-top-color:#36725c; border-radius:50%; animation:spin .8s linear infinite; }
    .spinner.small { width:12px; height:12px; border-width:1.5px; }
    @keyframes spin { to { transform:rotate(360deg); } }
    .results-stage { min-height:250px; overflow:visible; overflow-anchor:none; }
    .results-stage.is-empty { display:flex; flex-direction:column; justify-content:center; }
    .book-grid { display:grid; grid-template-columns:repeat(4,minmax(0,1fr)); gap:28px 20px; }
    .book-card { min-width:0; overflow:hidden; border:1px solid #e9ede8; border-radius:11px; background:#fff; transition:transform .22s, box-shadow .22s; }
    .book-card:hover { transform:translateY(-4px); box-shadow:0 12px 30px #243b3212; }
    .book-cover { position:relative; min-height:240px; margin:13px 13px 0; padding:20px 18px; overflow:hidden; display:flex; flex-direction:column; justify-content:center; color:#f6f1e3; background:#315c50; box-shadow:4px 7px 12px #162f2820; }
    .book-cover::before { position:absolute; content:""; inset:9px; border:1px solid #ffffff48; pointer-events:none; }
    .book-cover::after { position:absolute; content:""; width:112px; height:112px; right:-30px; top:-26px; border-radius:50%; background:#ffffff15; }
    .book-cover.cover-1 { color:#f8f0dd; background:#ac6948; }
    .book-cover.cover-2 { color:#eff0dc; background:#656c4a; }
    .book-cover.cover-3 { color:#f5e9dd; background:#536e80; }
    .book-cover.cover-4 { color:#f6ebd4; background:#84614b; }
    .book-cover.cover-kicker { color:#fff; }
    .cover-kicker { position:absolute; top:25px; left:22px; z-index:1; font-size:7px; font-weight:700; letter-spacing:.17em; text-transform:uppercase; opacity:.82; }
    .cover-decoration { position:absolute; top:44px; right:26px; width:46px; height:46px; border:1px solid #ffffff65; border-radius:50%; }
    .cover-decoration::before,.cover-decoration::after { position:absolute; content:""; border:1px solid #ffffff57; border-radius:50%; }
    .cover-decoration::before { inset:7px; }
    .cover-decoration::after { inset:15px; }
    .book-cover strong { position:relative; z-index:1; max-width:90%; margin-top:34px; font-family:Georgia,"Times New Roman",serif; font-size:23px; font-weight:500; line-height:1.15; text-wrap:pretty; }
    .cover-rule { width:30px; height:1px; margin:16px 0 9px; background:currentColor; opacity:.7; }
    .book-cover small { font-family:Georgia,serif; font-size:11px; }
    .cover-imprint { position:absolute; bottom:25px; left:22px; font-size:6px; font-weight:700; letter-spacing:.18em; opacity:.72; }
    .book-info { padding:14px 15px 16px; }
    .book-categories { min-height:21px; display:flex; flex-wrap:wrap; align-items:center; gap:5px; }
    .category-chip { padding:4px 7px; border-radius:20px; color:#557665; background:#edf4ed; font-size:9px; font-weight:700; }
    .availability { display:inline-flex; align-items:center; gap:5px; margin-left:auto; color:#578267; font-size:9px; white-space:nowrap; }
    .availability-dot { width:6px; height:6px; border-radius:50%; background:#76a885; }
    .availability.unavailable { color:#a36550; }
    .availability.unavailable .availability-dot { background:#c88169; }
    .book-info h3 { min-height:42px; margin:12px 0 4px; color:#263b32; font-family:Georgia,"Times New Roman",serif; font-size:17px; font-weight:600; line-height:1.25; }
    .book-author { min-height:30px; margin:0; overflow:hidden; color:#87918b; font-size:10px; line-height:1.5; text-overflow:ellipsis; }
    .price-row { min-height:48px; margin-top:12px; padding-top:11px; display:flex; align-items:flex-end; justify-content:space-between; gap:5px; border-top:1px solid #eef0ec; }
    .old-price { display:block; margin-bottom:2px; color:#a2aaa4; font-size:9px; text-decoration:line-through; }
    .sale-price { color:#2d634e; font-size:16px; letter-spacing:-.3px; }
    .stock-note { padding-bottom:2px; color:#9aa39c; font-size:9px; text-align:right; }
    .empty-state { width:100%; min-height:250px; display:flex; flex-direction:column; align-items:center; justify-content:center; padding:30px; border:1px dashed #dce5dc; border-radius:12px; background:#fafcf9; text-align:center; animation:empty-state-in .18s ease-out both; }
    @keyframes empty-state-in { from { opacity:0; transform:translateY(5px); } to { opacity:1; transform:translateY(0); } }
    .empty-icon { width:46px; height:46px; display:grid; place-items:center; border-radius:50%; color:#608170; background:#eaf1e9; font-size:30px; }
    .empty-state h3 { margin:16px 0 6px; color:#30473b; font-family:Georgia,serif; font-size:22px; font-weight:500; }
    .empty-state p { margin:0; color:#87918a; font-size:12px; }
    .text-button { margin-top:16px; padding:9px 12px; border:0; border-radius:6px; color:#2f6a52; background:#eaf2ea; font:inherit; font-size:11px; font-weight:700; cursor:pointer; transition:color .16s ease, background-color .16s ease, transform .16s ease; }
    .text-button:hover { color:#214a39; background:#dfece0; transform:translateY(-1px); }
    .error-panel { min-height:155px; display:flex; align-items:center; gap:14px; padding:23px; border:1px solid #f0d9d1; border-radius:10px; background:#fff9f7; }
    .error-icon { width:28px; height:28px; flex:0 0 auto; display:grid; place-items:center; border-radius:50%; color:#a14d38; background:#f8e7e1; font-weight:800; }
    .error-panel strong { color:#704638; font-size:13px; }
    .error-panel p { margin:5px 0 0; color:#8d7168; font-size:11px; line-height:1.5; }
    .retry-button { margin-left:auto; padding:10px 13px; border:1px solid #dec3b9; border-radius:6px; color:#784b3d; background:#fff; font:inherit; font-size:11px; font-weight:700; cursor:pointer; transition:color .16s ease, background-color .16s ease, border-color .16s ease, transform .16s ease; }
    .retry-button:hover { border-color:#cda79a; background:#fff3ef; transform:translateY(-1px); }
    .refresh-error { margin:0 0 14px; padding:10px 13px; display:flex; align-items:center; justify-content:space-between; gap:12px; border:1px solid #f0d9d1; border-radius:8px; color:#8d5948; background:#fff9f7; font-size:11px; }
    .refresh-error .text-button { flex:0 0 auto; margin:0; }
    .pagination { display:flex; align-items:center; justify-content:space-between; margin-top:35px; padding-top:20px; border-top:1px solid #edf0ec; }
    .page-button { min-width:110px; padding:10px 13px; border:1px solid #e4eae4; border-radius:7px; color:#436553; background:#fff; font:inherit; font-size:11px; font-weight:700; cursor:pointer; transition:color .16s ease, background-color .16s ease, border-color .16s ease, box-shadow .16s ease, transform .16s ease; }
    .page-button:not(:disabled):hover { border-color:#b9d0bf; background:#f5f9f4; transform:translateY(-1px); }
    .page-button.next:not(:disabled):hover { border-color:#245a43; background:#245a43; box-shadow:0 4px 12px #245a4320; }
    .page-button.next { color:#fff; border-color:#2e674f; background:#2e674f; text-align:right; }
    .page-button:disabled { color:#b8c0ba; border-color:#edf0ed; background:#fafbfa; cursor:not-allowed; }
    .page-indicator { color:#89948c; font-size:11px; }
    .page-indicator strong { color:#365e4b; }
    .footer { min-height:103px; max-width:1240px; margin:0 auto; padding:20px 36px; display:flex; align-items:center; justify-content:space-between; gap:20px; border-top:1px solid #e9ede8; }
    .footer-brand { font-size:14px; }
    .footer-brand .brand-mark { width:26px; height:26px; font-size:18px; }
    .footer p,.footer-note { color:#98a19a; font-size:10px; }
    .sr-only { position:absolute; width:1px; height:1px; padding:0; margin:-1px; overflow:hidden; clip:rect(0,0,0,0); white-space:nowrap; border:0; }
    @media (prefers-reduced-motion: reduce) { .empty-state { animation:none; } .hero-cta,.search-box,.clear-search,.category-filter select,.page-size-filter select,.text-button,.retry-button,.page-button,.book-card { transition:none; } .spinner { animation-duration:1.8s; } }
    @media (max-width:900px) { .hero { padding-right:6%; padding-left:6%; } .catalog-section { padding-right:28px; padding-left:28px; } .book-grid { grid-template-columns:repeat(3,minmax(0,1fr)); } .book-cover { min-height:225px; } }
    @media (max-width:700px) { .topbar { height:66px; padding:0 20px; } .topbar-note { display:none; } .brand { font-size:16px; } .catalog-link { font-size:11px; } .hero { min-height:unset; grid-template-columns:1fr; gap:5px; padding:53px 26px 28px; border-radius:0 0 20px 20px; } h1 { font-size:58px; } .hero-description { max-width:430px; font-size:13px; } .hero-art { height:235px; max-width:410px; width:100%; margin:0 auto; transform:scale(.86); transform-origin:top center; } .catalog-section { padding:54px 20px 62px; } .section-heading { align-items:flex-start; } .catalog-count { flex-direction:column; align-items:flex-end; gap:0; padding-top:14px; font-size:9px; text-align:right; } .catalog-count strong { font-size:23px; } .filters { display:grid; grid-template-columns:1fr 1fr; gap:9px; padding:10px; } .search-box { grid-column:1 / -1; } .category-filter,.page-size-filter { justify-content:space-between; padding:0 2px; font-size:10px; } .category-filter select { flex:1; min-width:0; } .book-grid { grid-template-columns:repeat(2,minmax(0,1fr)); gap:13px; } .book-cover { min-height:200px; margin:9px 9px 0; padding:14px; } .book-cover strong { font-size:19px; } .cover-kicker { left:18px; top:20px; font-size:6px; } .cover-imprint { bottom:20px; left:18px; font-size:5px; } .book-info { padding:11px 10px 12px; } .book-info h3 { min-height:43px; font-size:15px; } .book-author { font-size:9px; } .availability { font-size:8px; } .stock-note { max-width:64px; font-size:8px; } .sale-price { font-size:14px; } .footer { flex-wrap:wrap; justify-content:center; padding:21px 18px; text-align:center; } .footer p { width:100%; order:2; margin:0; } .footer-note { width:100%; order:3; margin-top:-12px; } }
    @media (max-width:390px) { .book-cover { min-height:176px; } .book-cover strong { font-size:17px; } .hero-art { margin-bottom:-20px; transform:scale(.74); } h1 { font-size:51px; } }
  `]
})
export class AppComponent {
  private readonly api = inject(CatalogApiService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private readonly requests = new Subject<CatalogQuery>();
  @ViewChild('resultsStage') private resultsStage?: ElementRef<HTMLElement>;
  private lastQuery: CatalogQuery = { search: '', category: '', page: 0, size: 8 };
  reservedResultsHeight = 250;

  books: CatalogBook[] = [];
  searchText = '';
  selectedCategory = '';
  pageNumber = 0;
  pageSize = 8;
  totalElements = 0;
  loading = true;
  hasLoaded = false;
  errorMessage: string | null = null;

  constructor() {
    this.requests.pipe(
      startWith(this.lastQuery),
      switchMap((query) => timer(220).pipe(
        switchMap(() => this.api.search(query).pipe(
          map((page) => ({ page, error: null as string | null })),
          catchError((error: unknown) => of({
            page: null,
            error: this.describeError(error)
          }))
        ))
      )),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe((result) => {
      const previousPositions = this.captureBookPositions();
      const stage = this.resultsStage?.nativeElement;
      if (stage) {
        this.reservedResultsHeight = Math.max(this.reservedResultsHeight, stage.getBoundingClientRect().height);
      }

      this.hasLoaded = true;
      this.loading = false;
      this.errorMessage = result.error;
      if (result.page) {
        this.books = result.page.items;
        this.pageNumber = result.page.page;
        this.pageSize = result.page.pageSize;
        this.totalElements = result.page.totalElements;
      } else if (this.books.length === 0) {
        this.totalElements = 0;
      }

      this.changeDetector.detectChanges();
      this.animateChangedCards(previousPositions);
    });
  }

  get totalPages(): number {
    return Math.ceil(this.totalElements / this.pageSize);
  }

  onSearchInput(event: Event): void {
    this.searchText = (event.target as HTMLInputElement).value;
    this.pageNumber = 0;
    this.reload();
  }

  onCategoryChange(event: Event): void {
    this.selectedCategory = (event.target as HTMLSelectElement).value;
    this.pageNumber = 0;
    this.reload();
  }

  onPageSizeChange(event: Event): void {
    this.pageSize = Number((event.target as HTMLSelectElement).value);
    this.pageNumber = 0;
    this.reload();
  }

  clearSearch(): void {
    this.searchText = '';
    this.pageNumber = 0;
    this.reload();
  }

  clearFilters(): void {
    this.searchText = '';
    this.selectedCategory = '';
    this.pageNumber = 0;
    this.reload();
  }

  goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages || page === this.pageNumber) return;
    this.pageNumber = page;
    this.reload();
  }

  reload(): void {
    this.loading = true;
    this.errorMessage = null;
    this.lastQuery = {
      search: this.searchText,
      category: this.selectedCategory,
      page: this.pageNumber,
      size: this.pageSize
    };
    this.requests.next(this.lastQuery);
  }

  trackBook(_index: number, book: CatalogBook): number {
    return book.id;
  }

  coverClass(index: number): string {
    return `cover-${index % 5}`;
  }

  private captureBookPositions(): Map<number, DOMRect> {
    const stage = this.resultsStage?.nativeElement;
    const positions = new Map<number, DOMRect>();
    if (!stage) return positions;

    stage.querySelectorAll<HTMLElement>('[data-book-id]').forEach((card) => {
      positions.set(Number(card.dataset['bookId']), card.getBoundingClientRect());
    });
    return positions;
  }

  private animateChangedCards(previousPositions: Map<number, DOMRect>): void {
    requestAnimationFrame(() => {
      const stage = this.resultsStage?.nativeElement;
      if (!stage) return;

      const stageHeight = stage.getBoundingClientRect().height;
      if (stageHeight > this.reservedResultsHeight) {
        this.reservedResultsHeight = stageHeight;
        this.changeDetector.markForCheck();
      }

      if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;

      for (const card of Array.from(stage.querySelectorAll<HTMLElement>('[data-book-id]'))) {
        const id = Number(card.dataset['bookId']);
        const previous = previousPositions.get(id);
        const current = card.getBoundingClientRect();

        if (!previous) {
          card.animate(
            [{ opacity: 0, transform: 'translateY(5px)' }, { opacity: 1, transform: 'translateY(0)' }],
            { duration: 170, easing: 'cubic-bezier(.2,.7,.2,1)' }
          );
          continue;
        }

        const x = previous.left - current.left;
        const y = previous.top - current.top;
        if ((x !== 0 || y !== 0) && !card.matches(':hover')) {
          card.animate(
            [{ transform: `translate(${x}px, ${y}px)` }, { transform: 'translate(0, 0)' }],
            { duration: 190, easing: 'cubic-bezier(.2,.7,.2,1)' }
          );
        }
      }
    });
  }

  private describeError(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      if (error.status === 0) return 'Não foi possível conectar ao BFF. Confira se a API e o BFF estão em execução e tente novamente.';
      if (error.status === 502) return 'O BFF não conseguiu obter uma resposta da API do catálogo.';
      return `O serviço respondeu com status ${error.status}. Tente novamente em instantes.`;
    }
    return 'Ocorreu um erro inesperado ao consultar o catálogo.';
  }
}
