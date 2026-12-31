# Configurar envio de e-mail no Render Free com Resend

O plano Free do Render pode bloquear conexões SMTP externas. O backend também suporta o Resend pela API HTTPS na porta 443.

## Configuração no Render

1. Crie uma conta no Resend e verifique um domínio que controla. Configure os registos DNS que o Resend indicar.
2. Crie uma API key com permissão de envio (`Sending access`) para esse domínio.
3. Em Render > Environment, configure:

```text
MAIL_ENABLED=true
MAIL_PROVIDER=resend
MAIL_FROM=Aprenda a Codar <nao-responda@SEU-DOMINIO-VERIFICADO>
RESEND_API_KEY=re_SUA_CHAVE
```

`MAIL_FROM` precisa usar o domínio verificado no Resend. Não use um endereço Gmail como remetente, a menos que o domínio correspondente tenha sido verificado e autorizado no Resend.

4. As variáveis `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_AUTH`, `SMTP_STARTTLS` e `SMTP_STARTTLS_REQUIRED` não são usadas quando `MAIL_PROVIDER=resend`. Podem ficar no Render, mas não são necessárias para este provedor.
5. Salve as variáveis e faça um novo deploy. Teste cadastro e recuperação de palavra-passe.

A chave Resend é segredo do backend; não a coloque no frontend, no Git ou em `VITE_*`.

## Desenvolvimento local

Adicione as mesmas variáveis ao `.env` do backend. Para alternar para Gmail SMTP, use `MAIL_PROVIDER=smtp` e as variáveis SMTP já existentes.
