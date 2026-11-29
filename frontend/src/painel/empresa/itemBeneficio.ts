import type { TipoBeneficio } from '../../lib/api'

// Um benefício enquanto o formulário está aberto: os números ficam como texto até o envio.
export type ItemBeneficio = { chave: number; tipo: TipoBeneficio; valor: string; categoria: string }

let proxima = 0
export const novoItem = (tipo: TipoBeneficio, valor = '', categoria = ''): ItemBeneficio => ({ chave: proxima++, tipo, valor, categoria })
