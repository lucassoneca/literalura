import type { CSSProperties } from 'react';
import { nomesDosAutores } from '../services/formato';
import type { Livro } from '../types';

const CORES = ['prata', 'grafite', 'tijolo', 'clara', 'chumbo'];

interface LombadaProps {
  livro: Livro;
  aberto: boolean;
  onAbrir: () => void;
}

/** O livro visto de lado. Altura, largura e cor vêm do id, então não mudam entre as visitas. */
export default function Lombada({ livro, aberto, onAbrir }: LombadaProps) {
  const estilo = {
    '--altura': `${78 + ((livro.id * 37) % 23)}%`,
    '--largura': `${54 + ((livro.id * 17) % 28)}px`,
  } as CSSProperties;

  return (
    <button
      className={`lombada lombada-${CORES[livro.id % CORES.length]}`}
      style={estilo}
      aria-pressed={aberto}
      aria-label={`${livro.titulo}, de ${nomesDosAutores(livro.autores)}`}
      onClick={onAbrir}
    >
      <strong>{livro.titulo}</strong>
      <span>{livro.autores[0]?.nome.split(' ').at(-1)}</span>
    </button>
  );
}
