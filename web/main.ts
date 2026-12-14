import "zone.js";
import { Component, OnDestroy, OnInit } from "@angular/core";
import { bootstrapApplication } from "@angular/platform-browser";

interface Evento { chave: string; matricula: string; competencia: string; centavos: number; estado?: string }
@Component({
  selector: "painel-folha",
  standalone: true,
  template: `
    <header><strong>folha / laboratório</strong><span>Ambiente de demonstração</span></header>
    <main>
      <h1>Créditos de folha</h1>
      <p>Envie um crédito fictício. Repita a operação para testar se o mesmo lançamento entra duas vezes.</p>
      <button (click)="enviar(false)" [disabled]="ocupado">Novo crédito</button>
      <button (click)="enviar(true)" [disabled]="!ultimo || ocupado">Reenviar último</button>
      <div role="status">{{mensagem}}</div>
      @if (erro) { <p role="alert">{{erro}}</p> }
      <div class="lista"><table>
        <thead><tr><th>Chave</th><th>Matrícula</th><th>Mês</th><th>Crédito</th><th>Estado</th></tr></thead>
        <tbody>
          @for (e of eventos; track e.chave) {
            <tr><td>{{e.chave}}</td><td>{{e.matricula}}</td><td>{{e.competencia}}</td>
            <td>{{reais.format(e.centavos / 100)}}</td><td><b>{{e.estado}}</b></td></tr>
          } @empty { <tr><td colspan="5">Nenhum evento disponível.</td></tr> }
        </tbody>
      </table></div>
      <small>Últimos 50 eventos · dados sintéticos · atualização a cada 3 segundos</small>
    </main>`
})
class Painel implements OnInit, OnDestroy {
  eventos: Evento[] = [];
  ultimo?: Evento;
  ocupado = false;
  mensagem = "";
  erro = "";
  reais = new Intl.NumberFormat("pt-BR", {style:"currency",currency:"BRL"});
  timer?: number;
  ngOnInit() {
    void this.carregar();
    this.timer=window.setInterval(()=>this.carregar(),3000);
  }
  ngOnDestroy() { window.clearInterval(this.timer); }
  async carregar() {
    try {
      const r=await fetch("/api/eventos",{signal:AbortSignal.timeout(5000)});
      if(!r.ok) throw Error();
      this.eventos=await r.json();
      this.erro="";
    } catch { this.erro="Não foi possível atualizar a lista. Confira a API."; }
  }
  async enviar(repetir:boolean) {
    if(this.ocupado) return;
    this.ocupado=true;
    if(!repetir) this.ultimo={chave:crypto.randomUUID(),competencia:"2026-10",matricula:"DEMO-42",centavos:12590};
    try {
      const r=await fetch("/api/eventos",{method:"POST",headers:{"Content-Type":"application/json"},
        body:JSON.stringify(this.ultimo),signal:AbortSignal.timeout(5000)});
      this.mensagem=r.status===202?"Crédito recebido.":r.status===200?"O crédito já existe. Nenhuma duplicação.":"Confira o conteúdo e a chave.";
      await this.carregar();
    } catch { this.mensagem="Sem confirmação. Reenvie o último crédito com a mesma chave."; }
    finally { this.ocupado=false; }
  }
}
bootstrapApplication(Painel);
