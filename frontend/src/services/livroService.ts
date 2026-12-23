import { apiRequest } from './api';
import type { Autor, Livro, LivroEncontrado, ResultadoBusca } from '../types';

export const listarLivros = (texto: string, idioma: string) =>
  apiRequest<Livro[]>(`/livros?${new URLSearchParams({ texto, idioma })}`);
export const listarIdiomas = () => apiRequest<string[]>('/livros/idiomas');
export const removerLivro = (id: number) => apiRequest<void>(`/livros/${id}`, { method: 'DELETE' });
export const adicionarLivro = ({ fonte, codigo }: LivroEncontrado) =>
  apiRequest<Livro>('/livros', { method: 'POST', body: JSON.stringify({ fonte, codigo }) });

export const listarAutores = () => apiRequest<Autor[]>('/autores');
export const listarVivosEm = (ano: number) => apiRequest<Autor[]>(`/autores?vivosEm=${ano}`);

export const buscarNoCatalogo = (titulo: string) =>
  apiRequest<ResultadoBusca>(`/catalogo?${new URLSearchParams({ titulo })}`);
