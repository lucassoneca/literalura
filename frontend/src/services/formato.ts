import type { AutorDoLivro } from '../types';

const nomes = new Intl.DisplayNames('pt-BR', { type: 'language' });

export const nomeDoIdioma = (sigla: string) => {
  const nome = nomes.of(sigla) ?? sigla;
  return nome.charAt(0).toUpperCase() + nome.slice(1);
};

export const nomesDosAutores = (autores: AutorDoLivro[]) =>
  autores.map((autor) => autor.nome).join(', ') || 'Autor desconhecido';

export const periodo = ({ anoNascimento, anoFalecimento }: AutorDoLivro) =>
  anoNascimento || anoFalecimento ? `${anoNascimento ?? '?'} a ${anoFalecimento ?? '?'}` : 'Datas desconhecidas';
