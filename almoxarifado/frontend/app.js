const $ = seletor => document.querySelector(seletor);

function avisar(mensagem, erro = false) {
  $('#aviso').textContent = mensagem;
  $('#aviso').className = erro ? 'erro' : '';
}

async function chamar(rota, opcoes) {
  let resposta;
  try {
    resposta = await fetch(rota, opcoes);
  } catch {
    throw new Error('Servidor fora do ar. Execute o backend Java.');
  }
  const dados = await resposta.json();
  if (!resposta.ok) throw new Error(dados.erro);
  return dados;
}

// Monta a tabela usando textContent (o texto digitado nunca vira HTML)
function tabela(destino, colunas, linhas, classe = () => '') {
  const area = $(destino);
  area.textContent = '';
  if (!linhas.length) {
    area.textContent = 'Nenhum registro.';
    return;
  }
  const t = document.createElement('table');
  const cabecalho = t.createTHead().insertRow();
  colunas.forEach(([titulo]) => {
    const th = document.createElement('th');
    th.textContent = titulo;
    cabecalho.appendChild(th);
  });
  const corpo = t.createTBody();
  linhas.forEach(item => {
    const tr = corpo.insertRow();
    tr.className = classe(item);
    colunas.forEach(([, valor]) => tr.insertCell().textContent = valor(item));
  });
  area.appendChild(t);
}

const colunasMaterial = [
  ['Código', m => m.id],
  ['Material', m => m.nome],
  ['Tipo', m => m.tipo],
  ['Quantidade', m => `${m.quantidade} ${m.unidade}`],
  ['Mínimo', m => m.minimo],
  ['Situação', m => m.repor ? 'Repor' : 'OK']
];

const carregar = {
  async consultar() {
    const busca = encodeURIComponent($('#busca').value);
    const lista = await chamar('/api/materiais?busca=' + busca);
    tabela('#lista', colunasMaterial, lista, m => m.repor ? 'repor' : '');
  },
  async baixo() {
    const lista = await chamar('/api/estoque-baixo');
    tabela('#lista-baixo', colunasMaterial, lista, () => 'repor');
  },
  async historico() {
    tabela('#lista-historico', [
      ['Data e hora', m => m.dataHora],
      ['Tipo', m => m.tipo],
      ['Material', m => m.material],
      ['Quantidade', m => m.quantidade],
      ['Saldo', m => m.saldo]
    ], await chamar('/api/historico'));
  },
  entrada: preencherSelects,
  saida: preencherSelects
};

async function preencherSelects() {
  const lista = await chamar('/api/materiais');
  document.querySelectorAll('.materiais').forEach(select => {
    const escolhido = select.value;
    select.replaceChildren(...lista.map(m =>
      new Option(`${m.nome} (disponível: ${m.quantidade})`, m.id)));
    if (escolhido) select.value = escolhido;
  });
}

async function abrir(tela) {
  avisar('');
  document.querySelectorAll('section').forEach(s => s.classList.toggle('visivel', s.id === tela));
  document.querySelectorAll('nav button').forEach(b => b.classList.toggle('ativo', b.dataset.tela === tela));
  try {
    if (carregar[tela]) await carregar[tela]();
  } catch (e) {
    avisar(e.message, true);
  }
}

document.querySelectorAll('nav button').forEach(b => b.onclick = () => abrir(b.dataset.tela));
$('#busca').oninput = () => carregar.consultar().catch(e => avisar(e.message, true));

document.querySelectorAll('form').forEach(form => form.onsubmit = async evento => {
  evento.preventDefault();
  try {
    await chamar(form.dataset.rota, { method: 'POST', body: new URLSearchParams(new FormData(form)) });
    form.reset();
    await preencherSelects();
    avisar(form.dataset.ok);
  } catch (e) {
    avisar(e.message, true);
  }
});

abrir('consultar');
