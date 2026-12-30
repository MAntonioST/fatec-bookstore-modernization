import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CatalogPage, CatalogQuery } from './catalog.models';

@Injectable({ providedIn: 'root' })
export class CatalogApiService {
  private readonly http = inject(HttpClient);
  private readonly endpoint = '/bff/v1/catalog';

  search(query: CatalogQuery): Observable<CatalogPage> {
    let params = new HttpParams()
      .set('page', query.page)
      .set('size', query.size);

    const search = query.search.trim();
    if (search) params = params.set('search', search);
    if (query.category) params = params.set('category', query.category);

    return this.http.get<CatalogPage>(this.endpoint, { params });
  }
}
