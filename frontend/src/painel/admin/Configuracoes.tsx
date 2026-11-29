import { useState, type FormEvent } from 'react'
import { ArrowClockwiseIcon, PlusIcon, TrashIcon } from '@phosphor-icons/react'
import { coinName } from '../../content'
import { api, type Configuracoes as Valores, type DataComemorativa } from '../../lib/api'
import { useFormSubmit } from '../../lib/useFormSubmit'
import { useLoad } from '../../lib/useLoad'
import { useTitle } from '../../lib/useTitle'
import { TelaLogada } from '../../components/Conta'
import { PageTitle } from '../../components/Shell'
import { Bento, Bloco, Coluna } from '../../components/Bento'
import { ActionButton, IconButton } from '../../components/controls'
import { FormAlert, SelectField, TextField } from '../../components/fields'
import { Notice } from '../../components/states'
import { Opcao } from '../professor/RegrasMoeda'

const MESES = ['janeiro', 'fevereiro', 'março', 'abril', 'maio', 'junho', 'julho', 'agosto', 'setembro', 'outubro', 'novembro', 'dezembro']

// Texto do campo → número, ou null quando vazio (a API responde qual campo falta).
const numero = (v: string) => (v.trim() === '' ? null : Number(v))
const texto = (v: number | null | undefined) => v?.toString() ?? ''

// 2.1: os valores que o sistema inteiro usa. Valem para as próximas operações: cupom já emitido
// guarda a própria validade, e a cota já creditada guarda o valor dela.
export function Configuracoes() {
  useTitle('Configurações')
  const valores = useLoad(api.configuracoes.ler)
  return (
    <TelaLogada>
      <PageTitle title="Configurações" lead="Valem para o que acontecer daqui em diante. O que já foi emitido ou creditado não muda." />
      <div className="mt-8">
        {valores.error ? (
          <div className="grid justify-items-start gap-4">
            <FormAlert>{valores.error.message}</FormAlert>
            <ActionButton variant="outline" onClick={valores.reload}>
              <ArrowClockwiseIcon size={18} aria-hidden />
              Tentar de novo
            </ActionButton>
          </div>
        ) : valores.data ? (
          <Formulario inicial={valores.data} />
        ) : (
          <p role="status" className="text-ink-soft">
            Carregando configurações…
          </p>
        )}
      </div>
    </TelaLogada>
  )
}

type Data = { chave: number; dia: string; mes: string; nome: string }
let proximaChave = 0
const linha = (d?: DataComemorativa): Data => ({ chave: proximaChave++, dia: texto(d?.dia), mes: texto(d?.mes), nome: d?.nome ?? '' })

function Formulario({ inicial }: { inicial: Valores }) {
  const { formRef, sending, errors, alert, submit, clear } = useFormSubmit()
  const [cota, setCota] = useState(texto(inicial.cotaSemestral))
  const [validade, setValidade] = useState(texto(inicial.validadeCupomDias))
  const [percentual, setPercentual] = useState(texto(inicial.percentualMaximoBeneficios))
  const [estornar, setEstornar] = useState(inicial.estornarAoExpirar)
  const [datas, setDatas] = useState(() => inicial.datasComemorativas.map(linha))
  const [regras, setRegras] = useState(inicial.regrasPadrao)
  const [maximo, setMaximo] = useState(texto(inicial.regrasPadrao.valorMaximo))
  const [mensal, setMensal] = useState(texto(inicial.regrasPadrao.limiteMensal))
  const [salvo, setSalvo] = useState(false)

  // Toda mudança apaga o "salvo" e o erro do campo, que já não descrevem o formulário.
  const mudou = (campo?: string) => {
    setSalvo(false)
    if (campo) clear(campo)
  }
  const mudarData = (chave: number, parte: Partial<Data>) => {
    setDatas((atual) => atual.map((d) => (d.chave === chave ? { ...d, ...parte } : d)))
    mudou('datasComemorativas')
  }

  const salvar = async (e: FormEvent) => {
    e.preventDefault()
    const ok = await submit(async () => {
      const salvos = await api.configuracoes.salvar({
        cotaSemestral: numero(cota),
        validadeCupomDias: numero(validade),
        percentualMaximoBeneficios: numero(percentual),
        estornarAoExpirar: estornar,
        datasComemorativas: datas.map((d) => ({ dia: Number(d.dia), mes: Number(d.mes), nome: d.nome })),
        regrasPadrao: { ...regras, valorMaximo: numero(maximo), limiteMensal: numero(mensal) },
      })
      setDatas(salvos.datasComemorativas.map(linha))
    })
    setSalvo(ok)
  }

  return (
    <form ref={formRef} noValidate onSubmit={salvar} className="grid gap-6">
      <Bento>
        <Coluna className="lg:col-span-7">
          <Bloco titulo={`${coinName(2)} e cupons`} flush className="md:col-span-6">
            <div className="grid gap-5 p-5 sm:p-7 @lg:grid-cols-2">
              <TextField
                label="Cota do semestre"
                inputMode="numeric"
                value={cota}
                hint={`Quanto cada professor recebe por semestre. De 1 a 100.000 ${coinName(2)}.`}
                onChange={(e) => {
                  setCota(e.target.value)
                  mudou('cotaSemestral')
                }}
                error={errors.cotaSemestral}
              />
              <TextField
                label="Validade do cupom"
                inputMode="numeric"
                value={validade}
                hint="Em dias, de 1 a 365. Depois disso o cupom expira."
                onChange={(e) => {
                  setValidade(e.target.value)
                  mudou('validadeCupomDias')
                }}
                error={errors.validadeCupomDias}
              />
              <div className="@lg:col-span-2">
                <Opcao
                  label={`Cupom expirado devolve os ${coinName(2)}`}
                  dica="O valor volta às carteiras de onde saiu. Desligado, o resgate vencido fica gasto."
                  checked={estornar}
                  onChange={(v) => {
                    setEstornar(v)
                    mudou()
                  }}
                />
              </div>
            </div>
          </Bloco>
          <Bloco titulo="Datas comemorativas" flush className="md:col-span-6">
            <div className="grid gap-5 p-5 sm:p-7">
              <TextField
                label="Teto dos descontos, em %"
                inputMode="numeric"
                value={percentual}
                hint="A soma do desconto na categoria com o bônus de data comemorativa não passa disto. De 0 a 100."
                onChange={(e) => {
                  setPercentual(e.target.value)
                  mudou('percentualMaximoBeneficios')
                }}
                error={errors.percentualMaximoBeneficios}
                className="max-w-xs"
              />
              <Datas datas={datas} erro={errors.datasComemorativas} erros={errors} onMudar={mudarData}
                onRemover={(chave) => {
                  setDatas((atual) => atual.filter((d) => d.chave !== chave))
                  mudou('datasComemorativas')
                }}
                onAdicionar={() => {
                  setDatas((atual) => [...atual, linha()])
                  mudou('datasComemorativas')
                }}
              />
            </div>
          </Bloco>
        </Coluna>
        <Coluna className="lg:col-span-5">
          <Bloco titulo="Regras de quem chega" elastico="esticar" flush className="md:col-span-6">
            <div className="grid gap-5 p-5 sm:p-7">
              <p className="text-sm text-ink-soft">
                Todo professor novo começa com estas regras de repasse e depois ajusta as dele. Mudar aqui não mexe em quem já está no sistema.
              </p>
              <Opcao
                label="Permitir repasse entre alunos"
                dica={`Alunos podem passar ${coinName(2)} recebidos a colegas da instituição.`}
                checked={regras.permiteRepasse}
                onChange={(v) => {
                  setRegras({ ...regras, permiteRepasse: v })
                  mudou()
                }}
              />
              <Opcao
                label="Exigir aprovação do professor"
                dica={`O pedido espera o professor aprovar; os ${coinName(2)} ficam reservados.`}
                checked={regras.exigeAprovacao}
                disabled={!regras.permiteRepasse}
                onChange={(v) => {
                  setRegras({ ...regras, exigeAprovacao: v })
                  mudou()
                }}
              />
              <Opcao
                label="Só para colegas do mesmo curso"
                dica="O colega precisa ser do curso de quem repassa."
                checked={regras.mesmoCurso}
                disabled={!regras.permiteRepasse}
                onChange={(v) => {
                  setRegras({ ...regras, mesmoCurso: v })
                  mudou()
                }}
              />
              <div className="grid gap-5 @lg:grid-cols-2">
                <TextField
                  label="Máximo por repasse"
                  inputMode="numeric"
                  placeholder="Sem limite"
                  disabled={!regras.permiteRepasse}
                  value={maximo}
                  onChange={(e) => {
                    setMaximo(e.target.value)
                    mudou('regrasPadrao.valorMaximo')
                  }}
                  error={errors['regrasPadrao.valorMaximo']}
                />
                <TextField
                  label="Máximo por aluno no mês"
                  inputMode="numeric"
                  placeholder="Sem limite"
                  disabled={!regras.permiteRepasse}
                  value={mensal}
                  onChange={(e) => {
                    setMensal(e.target.value)
                    mudou('regrasPadrao.limiteMensal')
                  }}
                  error={errors['regrasPadrao.limiteMensal']}
                />
              </div>
            </div>
          </Bloco>
        </Coluna>
      </Bento>
      {alert && <FormAlert>{alert}</FormAlert>}
      <div className="flex flex-wrap items-center gap-x-6 gap-y-3">
        <ActionButton type="submit" busy={sending}>
          {sending ? 'Salvando…' : 'Salvar configurações'}
        </ActionButton>
        <Notice>{salvo && 'Configurações salvas. Valem a partir de agora.'}</Notice>
      </div>
    </form>
  )
}

type DatasProps = {
  datas: Data[]
  erro?: string
  erros: Record<string, string | undefined>
  onMudar: (chave: number, parte: Partial<Data>) => void
  onRemover: (chave: number) => void
  onAdicionar: () => void
}

// O dia e o mês, sem ano: a data volta todo ano. O bônus da vantagem vale nesses dias.
function Datas({ datas, erro, erros, onMudar, onRemover, onAdicionar }: DatasProps) {
  return (
    <fieldset className="grid gap-4">
      <legend className="mb-1 font-medium">Dias com bônus</legend>
      {datas.length === 0 && <p className="text-sm text-ink-soft">Nenhuma data ainda. Sem datas, o bônus de data comemorativa não vale em nenhum dia.</p>}
      {datas.map((d, i) => (
        <div key={d.chave} className="flex flex-wrap items-start gap-3">
          <TextField
            label="Dia"
            inputMode="numeric"
            value={d.dia}
            onChange={(e) => onMudar(d.chave, { dia: e.target.value })}
            error={erros[`datasComemorativas[${i}].dia`]}
            className="w-24"
          />
          <SelectField
            label="Mês"
            placeholder="Mês"
            value={d.mes}
            onChange={(e) => onMudar(d.chave, { mes: e.target.value })}
            error={erros[`datasComemorativas[${i}].mes`]}
            className="w-44"
          >
            {MESES.map((m, n) => (
              <option key={m} value={n + 1}>
                {m}
              </option>
            ))}
          </SelectField>
          <TextField
            label="Nome"
            value={d.nome}
            maxLength={60}
            placeholder="Dia do Professor"
            onChange={(e) => onMudar(d.chave, { nome: e.target.value })}
            error={erros[`datasComemorativas[${i}].nome`]}
            className="min-w-44 flex-1"
          />
          <div className="self-end pb-0.5">
            <IconButton label={`Remover ${d.nome || 'data'}`} icon={TrashIcon} tone="danger" onClick={() => onRemover(d.chave)} />
          </div>
        </div>
      ))}
      {erro && <FormAlert>{erro}</FormAlert>}
      <div>
        <ActionButton variant="outline" onClick={onAdicionar}>
          <PlusIcon size={18} weight="bold" aria-hidden />
          Adicionar data
        </ActionButton>
      </div>
    </fieldset>
  )
}
