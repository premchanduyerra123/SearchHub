export type Role = 'VIEWER' | 'ADMIN';
export type Session = { accessToken: string; role: Role };
export type Product = {
  id: string;
  name: string;
  category: string;
  priceCents: number;
};
export type SearchResult = {
  items: Product[];
  page: number;
  size: number;
  total: number;
  totalPages: number;
};
