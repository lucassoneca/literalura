-- Dados do Projeto Gutenberg, consultados em dezembro de 2026.
INSERT INTO autores (nome, ano_nascimento, ano_falecimento) VALUES
    ('Jane Austen', 1775, 1817), ('Mary Wollstonecraft Shelley', 1797, 1851), ('Lewis Carroll', 1832, 1898),
    ('Bram Stoker', 1847, 1912), ('Machado de Assis', 1839, 1908), ('Luís de Camões', NULL, 1580),
    ('Herman Melville', 1819, 1891), ('Franz Kafka', 1883, 1924), ('Miguel de Cervantes Saavedra', 1547, 1616),
    ('Victor Hugo', 1802, 1885), ('Charles Dickens', 1812, 1870);

INSERT INTO livros (titulo, fonte, codigo, downloads) VALUES
    ('Dom Casmurro', 'GUTENDEX', '55752', 4324),
    ('Memorias Posthumas de Braz Cubas', 'GUTENDEX', '54829', 2524),
    ('Os Lusíadas', 'GUTENDEX', '3333', 3735),
    ('Pride and Prejudice', 'GUTENDEX', '1342', 133250),
    ('Frankenstein; or, The modern Prometheus', 'GUTENDEX', '84', 213735),
    ('Alice''s Adventures in Wonderland', 'GUTENDEX', '11', 161597),
    ('Dracula', 'GUTENDEX', '345', 96605),
    ('Moby Dick; Or, The Whale', 'GUTENDEX', '2701', 177224),
    ('Metamorphosis', 'GUTENDEX', '5200', 53906),
    ('Don Quijote', 'GUTENDEX', '2000', 23030),
    ('Les misérables Tome I: Fantine', 'GUTENDEX', '17489', 10436),
    ('A Tale of Two Cities', 'GUTENDEX', '98', 75539);

INSERT INTO livro_autor (livro_id, autor_id)
SELECT l.id, a.id
FROM (VALUES
    ('55752', 'Machado de Assis'), ('54829', 'Machado de Assis'), ('3333', 'Luís de Camões'),
    ('1342', 'Jane Austen'), ('84', 'Mary Wollstonecraft Shelley'), ('11', 'Lewis Carroll'),
    ('345', 'Bram Stoker'), ('2701', 'Herman Melville'), ('5200', 'Franz Kafka'),
    ('2000', 'Miguel de Cervantes Saavedra'), ('17489', 'Victor Hugo'), ('98', 'Charles Dickens')
) AS v (codigo, nome)
JOIN livros l ON l.codigo = v.codigo
JOIN autores a ON a.nome = v.nome;

INSERT INTO livro_idiomas (livro_id, idioma)
SELECT id, CASE
    WHEN codigo IN ('55752', '54829', '3333') THEN 'pt'
    WHEN codigo = '2000' THEN 'es'
    WHEN codigo = '17489' THEN 'fr'
    ELSE 'en' END
FROM livros;
