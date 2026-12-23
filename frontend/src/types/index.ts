export type Fonte = 'GUTENDEX' | 'OPEN_LIBRARY';

export interface AutorDoLivro {
  nome: string;
  anoNascimento: number | null;
  anoFalecimento: number | null;
}

export interface Livro {
  id: number;
  titulo: string;
  autores: AutorDoLivro[];
  idiomas: string[];
  downloads: number | null;
  fonte: Fonte;
  codigo: string;
  link: string;
}

export interface Autor extends AutorDoLivro {
  id: number;
  livros: string[];
}

export type LivroEncontrado = Omit<Livro, 'id' | 'link'>;

export interface ResultadoBusca {
  fonte: Fonte;
  livros: LivroEncontrado[];
}
