import { useState } from 'react'
import { coinName, coins } from '../../content'
import { api, type Cupom, type VantagemCatalogo } from '../../lib/api'
import { dataHora } from '../../lib/format'
import { ActionButton } from '../../components/controls'
import { Dialog } from '../../components/Dialog'
import { FormAlert } from '../../components/fields'
import { QrCupom } from '../../components/QrCupom'
import { situacaoDoCupom } from '../textos'
import { ListState, rowClass } from '../../components/states'

// O cupom para mostrar na loja: QR (leva a empresa direto à confirmação) e o código para ditar.
// Enquanto espera a loja, o aluno pode desistir: os Egos voltam e o código deixa de valer.
export function CupomDialog({ cupom, onClose, onCancelado }: { cupom: Cupom | null; onClose: () => void; onCancelado: (c: Cupom) => void }) {
  return (
    <Dialog open={cupom !== null} onClose={onClose} title={cupom?.vantagem.nome ?? 'Cupom'} narrow>
      {cupom && <ConteudoDoCupom key={cupom.codigo} cupom={cupom} onCancelado={onCancelado} />}
    </Dialog>
  )
}

function ConteudoDoCupom({ cupom, onCancelado }: { cupom: Cupom; onCancelado: (c: Cupom) => void }) {
  const [desistindo, setDesistindo] = useState(false)
  const [busy, setBusy] = useState(false)
  const [erro, setErro] = useState<string | null>(null)
  const aguardando = cupom.status === 'AGUARDANDO_UTILIZACAO'

  const cancelar = async () => {
    setBusy(true)
    setErro(null)
    try {
      onCancelado(await api.alunos.cancelarCupom(cupom.codigo))
    } catch (e) {
      setErro(e instanceof Error ? e.message : 'Algo deu errado. Tente de novo.')
      setBusy(false)
    }
  }

  return (
    <div className="grid justify-items-center gap-5 text-center">
      {aguardando && <QrCupom codigo={cupom.codigo} />}
      <p className={`font-display text-2xl font-bold tracking-[0.06em] tabular-nums ${aguardando ? '' : 'text-ink-soft line-through decoration-1'}`}>
        {cupom.codigo}
      </p>
      {aguardando ? (
        <p className="max-w-[32ch] text-ink-soft">
          Mostre na {cupom.empresa.nome} até {dataHora(cupom.validade)}. A empresa lê o QR ou digita o código e confirma a troca.
        </p>
      ) : (
        <p className="text-ink-soft">{situacaoDoCupom(cupom)}.</p>
      )}
      {erro && <FormAlert>{erro}</FormAlert>}
      {aguardando &&
        (desistindo ? (
          <div className="grid w-full gap-4 rounded-[20px] p-5 text-left ring-1 ring-line">
            <p>
              Cancelar o resgate? {coins(cupom.valor)} voltam para o seu saldo e este código deixa de valer na {cupom.empresa.nome}.
            </p>
            <div className="flex flex-wrap justify-end gap-3">
              <ActionButton variant="quiet" onClick={() => setDesistindo(false)}>
                Manter cupom
              </ActionButton>
              <ActionButton variant="outline" busy={busy} onClick={cancelar}>
                {busy ? 'Cancelando…' : 'Cancelar resgate'}
              </ActionButton>
            </div>
          </div>
        ) : (
          <ActionButton variant="quiet" onClick={() => setDesistindo(true)}>
            Desistir deste resgate
          </ActionButton>
        ))}
    </div>
  )
}

type ConfirmarProps = { aluno: string; vantagem: VantagemCatalogo | null; onCancel: () => void; onResgatado: (c: Cupom) => void }

// Resgatar é gastar: pede confirmação com o custo à vista. O conteúdo só monta aberto, então o
// erro e o "ocupado" recomeçam a cada vantagem.
export function ConfirmarResgate({ aluno, vantagem, onCancel, onResgatado }: ConfirmarProps) {
  return (
    <Dialog
      open={vantagem !== null}
      onClose={onCancel}
      title="Resgatar vantagem"
      description={vantagem && `${vantagem.nome}, na ${vantagem.empresa.nome}, por ${coins(vantagem.custoEfetivo)}. Os ${coinName(2)} saem do seu saldo na hora e você recebe um cupom.`}
      narrow
    >
      {vantagem && <Acoes aluno={aluno} vantagem={vantagem} onCancel={onCancel} onResgatado={onResgatado} />}
    </Dialog>
  )
}

function Acoes({ aluno, vantagem, onCancel, onResgatado }: Omit<ConfirmarProps, 'vantagem'> & { vantagem: VantagemCatalogo }) {
  const [busy, setBusy] = useState(false)
  const [erro, setErro] = useState<string | null>(null)
  const resgatar = async () => {
    setBusy(true)
    setErro(null)
    try {
      onResgatado(await api.alunos.resgatar(aluno, vantagem.id))
    } catch (e) {
      setErro(e instanceof Error ? e.message : 'Algo deu errado. Tente de novo.')
      setBusy(false)
    }
  }
  return (
    <div className="grid gap-6">
      {erro && <FormAlert>{erro}</FormAlert>}
      <div className="flex flex-wrap justify-end gap-3">
        <ActionButton variant="outline" onClick={onCancel}>
          Cancelar
        </ActionButton>
        <ActionButton busy={busy} onClick={resgatar}>
          {busy ? 'Resgatando…' : 'Resgatar'}
        </ActionButton>
      </div>
    </div>
  )
}

type MeusCuponsProps = {
  cupons: { data: Cupom[] | null; error: { message: string } | null; reload: () => void }
  onAbrir: (c: Cupom) => void
}

// Os cupons do aluno: os que esperam a loja primeiro, depois os encerrados (usados, cancelados, expirados).
export function MeusCupons({ cupons, onAbrir }: MeusCuponsProps) {
  const ordenados = cupons.data?.toSorted((a, b) => Number(b.status === 'AGUARDANDO_UTILIZACAO') - Number(a.status === 'AGUARDANDO_UTILIZACAO')) ?? null
  return (
    <ListState
      items={ordenados}
      getKey={(c) => c.codigo}
      loading="Carregando cupons…"
      empty={{ text: 'Nenhum cupom ainda. Quando resgatar uma vantagem, o cupom aparece aqui para mostrar na loja.' }}
      error={cupons.error?.message}
      onRetry={cupons.reload}
    >
      {(c) => (
        <div className={`${rowClass} flex flex-wrap items-center justify-between gap-3`}>
          <p className="min-w-0">
            <span className="block font-medium break-words">{c.vantagem.nome}</span>
            <span className="block text-sm text-ink-soft">
              {c.empresa.nome} · <span className="tabular-nums">{c.codigo}</span> ·{' '}
              {situacaoDoCupom(c)}
            </span>
          </p>
          <ActionButton variant={c.status === 'AGUARDANDO_UTILIZACAO' ? 'outline' : 'quiet'} onClick={() => onAbrir(c)}>
            {c.status === 'AGUARDANDO_UTILIZACAO' ? 'Mostrar cupom' : 'Ver'}
          </ActionButton>
        </div>
      )}
    </ListState>
  )
}
