import { coins } from '../content'
import type { Cupom, Regras, StatusTransferencia, TipoBeneficio, TipoVantagem } from '../lib/api'
import { dataHora } from '../lib/format'

// Textos dos painéis que mais de uma tela usa.

export const nomeDoTipo: Record<TipoVantagem, string> = { DESCONTO: 'Desconto', PRODUTO: 'Produto', SERVICO: 'Serviço' }

// 2.5: o nome de cada benefício no formulário da empresa, e o que o valor dele mede.
export const nomeDoBeneficio: Record<TipoBeneficio, { nome: string; valor: 'percentual' | 'egos' | null }> = {
  DESCONTO_CATEGORIA: { nome: 'Desconto numa categoria', valor: 'percentual' },
  ENTREGA_GRATUITA: { nome: 'Entrega grátis', valor: null },
  CASHBACK: { nome: 'Egos de volta', valor: 'egos' },
  BONUS_DATA_COMEMORATIVA: { nome: 'Bônus em data comemorativa', valor: 'percentual' },
}

export const nomeDoStatus: Record<StatusTransferencia, string> = {
  PENDENTE: 'Esperando aprovação',
  APROVADA: 'Concluído',
  RECUSADA: 'Recusado pelo professor',
  CANCELADA: 'Cancelado',
}

// Onde o cupom está no ciclo (2.3), numa frase curta para as listas e para a conferência.
export function situacaoDoCupom(c: Cupom) {
  switch (c.status) {
    case 'CONFIRMADO':
      return `Usado em ${dataHora(c.dataUso ?? c.data)}`
    case 'CANCELADO':
      return `Cancelado em ${dataHora(c.dataEstorno ?? c.data)}`
    case 'EXPIRADO':
      return c.dataEstorno ? `Expirou em ${dataHora(c.validade)}, valor devolvido` : `Expirou em ${dataHora(c.validade)}`
    default:
      return `Vale até ${dataHora(c.validade)}`
  }
}

// As regras do professor em uma frase, para o aluno saber antes de pedir.
export function resumoDasRegras(r: Regras) {
  if (!r.permiteRepasse) return 'Não permite repasse.'
  const partes = [r.exigeAprovacao ? 'Precisa da aprovação do professor' : 'Sem aprovação: vai na hora']
  if (r.valorMaximo != null) partes.push(`até ${coins(r.valorMaximo)} por repasse`)
  if (r.limiteMensal != null) partes.push(`até ${coins(r.limiteMensal)} por mês`)
  if (r.mesmoCurso) partes.push('só para colegas do seu curso')
  return `${partes.join(', ')}.`
}
