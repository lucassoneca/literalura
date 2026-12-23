import { useEffect, useState } from 'react';
import type { CSSProperties } from 'react';
import Aviso from '../components/Aviso';
import { mensagemDoErro } from '../services/api';
import { periodo } from '../services/formato';
import { listarAutores, listarVivosEm } from '../services/livroService';
import type { Autor } from '../types';

export default function Autores() {
  const [autores, setAutores] = useState<Autor[] | null>(null);
  const [vivos, setVivos] = useState<number[]>([]);
  const [ano, setAno] = useState(1850);
  const [erro, setErro] = useState('');

  useEffect(() => {
    listarAutores().then(setAutores).catch((e) => setErro(mensagemDoErro(e)));
  }, []);

  // Quem estava vivo é resposta da API, consultada quando o controle para
  useEffect(() => {
    let atual = true;
    const espera = setTimeout(() => {
      listarVivosEm(ano)
        .then((lista) => atual && setVivos(lista.map((autor) => autor.id)))
        .catch((e) => atual && setErro(mensagemDoErro(e)));
    }, 120);
    return () => {
      atual = false;
      clearTimeout(espera);
    };
  }, [ano]);

  if (!autores) return erro ? <Aviso tipo="erro">{erro}</Aviso> : <Aviso>Carregando autores…</Aviso>;

  const comData = autores.filter((autor) => autor.anoNascimento !== null);
  const semData = autores.filter((autor) => autor.anoNascimento === null);

  // A linha começa e termina em uma década cheia
  const anos = comData.flatMap((a) => [a.anoNascimento!, a.anoFalecimento ?? a.anoNascimento! + 80]);
  const inicio = Math.floor(Math.min(1700, ...anos) / 50) * 50;
  const fim = Math.ceil(Math.max(1950, ...anos) / 50) * 50;
  const posicao = (valor: number) => `${((valor - inicio) / (fim - inicio)) * 100}%`;

  return (
    <>
      <h1>Quem estava vivo em <span className="numero">{ano}</span>?</h1>
      {erro && <Aviso tipo="erro">{erro}</Aviso>}
      <div className="linha-do-tempo" style={{ '--ano': posicao(ano) } as CSSProperties}>
        <div className="regua">
          <label htmlFor="ano" className="so-leitor">Ano</label>
          <input id="ano" type="range" min={inicio} max={fim} value={ano} onChange={(e) => setAno(Number(e.target.value))} />
          <div className="marcas numero" aria-hidden="true"><span>{inicio}</span><span>{fim}</span></div>
        </div>
        <ul>
          {comData.map((autor) => (
            <li key={autor.id} className={vivos.includes(autor.id) ? 'autor vivo' : 'autor'}>
              <p><strong>{autor.nome}</strong> <span className="numero">{periodo(autor)}</span></p>
              <div className="trilho" aria-hidden="true">
                <span style={{
                  left: posicao(autor.anoNascimento!),
                  right: `calc(100% - ${posicao(autor.anoFalecimento ?? autor.anoNascimento! + 80)})`,
                }} />
              </div>
            </li>
          ))}
        </ul>
      </div>
      <p className="resumo" role="status">
        {vivos.length === 0 ? 'Nenhum autor da estante' : vivos.length === 1 ? '1 autor da estante' : `${vivos.length} autores da estante`}
      </p>
      {semData.length > 0 && (
        <p className="sem-data">Fora da linha, por não ter o ano de nascimento: {semData.map((a) => a.nome).join(', ')}.</p>
      )}
    </>
  );
}
