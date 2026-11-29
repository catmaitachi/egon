import { ArrowDownIcon, ArrowUpIcon, PlusIcon, TrashIcon } from '@phosphor-icons/react'
import type { TipoBeneficio } from '../../lib/api'
import { ActionButton, IconButton } from '../../components/controls'
import { FormAlert, TextField } from '../../components/fields'
import { nomeDoBeneficio } from '../textos'
import { novoItem, type ItemBeneficio } from './itemBeneficio'

type Props = {
  itens: ItemBeneficio[]
  erro?: string
  onChange: (itens: ItemBeneficio[]) => void
}

// 2.5: o que a empresa acrescenta à vantagem. Cada tipo entra uma vez; a ordem é a da lista
// (e a do selo no catálogo). Desconto e bônus somam um percentual que o admin limita.
export function Beneficios({ itens, erro, onChange }: Props) {
  const usados = new Set(itens.map((i) => i.tipo))
  const livres = (Object.keys(nomeDoBeneficio) as TipoBeneficio[]).filter((t) => !usados.has(t))
  const mudar = (chave: number, parte: Partial<ItemBeneficio>) => onChange(itens.map((i) => (i.chave === chave ? { ...i, ...parte } : i)))
  const mover = (de: number, para: number) => {
    const lista = [...itens]
    const [item] = lista.splice(de, 1)
    lista.splice(para, 0, item)
    onChange(lista)
  }

  return (
    <fieldset className="grid gap-4">
      <legend className="mb-1 font-display text-xs font-semibold tracking-[0.08em] text-ink-soft uppercase">Benefícios adicionais</legend>
      {itens.length === 0 && <p className="text-sm text-ink-soft">Nenhum ainda. A vantagem vale como está; acrescente um benefício para ela se destacar no catálogo.</p>}
      {itens.map((item, i) => {
        const { nome, valor } = nomeDoBeneficio[item.tipo]
        return (
          <div key={item.chave} className="grid gap-3 rounded-[20px] p-4 ring-1 ring-line">
            <div className="flex items-center justify-between gap-3">
              <p className="font-medium">{nome}</p>
              <div className="flex gap-1.5">
                {i > 0 && <IconButton label={`Subir ${nome}`} icon={ArrowUpIcon} onClick={() => mover(i, i - 1)} />}
                {i < itens.length - 1 && <IconButton label={`Descer ${nome}`} icon={ArrowDownIcon} onClick={() => mover(i, i + 1)} />}
                <IconButton label={`Remover ${nome}`} icon={TrashIcon} tone="danger" onClick={() => onChange(itens.filter((x) => x.chave !== item.chave))} />
              </div>
            </div>
            {valor && (
              <div className="flex flex-wrap gap-3">
                <TextField
                  label={valor === 'percentual' ? 'Percentual' : 'Egos de volta'}
                  hint={valor === 'percentual' ? 'De 1 a 100%.' : 'Menos que o custo.'}
                  inputMode="numeric"
                  value={item.valor}
                  onChange={(e) => mudar(item.chave, { valor: e.target.value })}
                  className="w-36"
                />
                {item.tipo === 'DESCONTO_CATEGORIA' && (
                  <TextField
                    label="Categoria"
                    placeholder="Papelaria"
                    maxLength={60}
                    value={item.categoria}
                    onChange={(e) => mudar(item.chave, { categoria: e.target.value })}
                    className="min-w-44 flex-1"
                  />
                )}
              </div>
            )}
          </div>
        )
      })}
      {erro && <FormAlert>{erro}</FormAlert>}
      {livres.length > 0 && (
        <div className="flex flex-wrap gap-2">
          {livres.map((t) => (
            <ActionButton key={t} variant="outline" onClick={() => onChange([...itens, novoItem(t)])}>
              <PlusIcon size={16} weight="bold" aria-hidden />
              {nomeDoBeneficio[t].nome}
            </ActionButton>
          ))}
        </div>
      )}
    </fieldset>
  )
}
