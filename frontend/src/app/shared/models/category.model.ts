/** Backend `CategoryDTO` */
export interface CategoryDTO {
  id: number;
  name: string;
  slug: string;
  parentId?: number | null;
  parentName?: string | null;
  children?: CategoryDTO[];
}
