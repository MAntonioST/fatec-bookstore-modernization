export interface CatalogBook {
  id: number;
  title: string;
  author: string;
  publisher: string;
  isbn: string;
  listPrice: number;
  salePrice: number;
  stockQuantity: number;
  available: boolean;
  categoryNames: string[];
}

export interface CatalogPage {
  items: CatalogBook[];
  page: number;
  pageSize: number;
  totalElements: number;
}

export interface CatalogQuery {
  search: string;
  category: string;
  page: number;
  size: number;
}
