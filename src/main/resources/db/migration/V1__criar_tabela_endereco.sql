CREATE TABLE endereco (
    cep VARCHAR(8) NOT NULL PRIMARY KEY,
    logradouro VARCHAR(200),
    complemento VARCHAR(150),
    bairro VARCHAR(120),
    localidade VARCHAR(120),
    uf VARCHAR(2),
    ibge VARCHAR(20),
    gia VARCHAR(20),
    ddd VARCHAR(5),
    siafi VARCHAR(20)
);
