# Envio de e-mail gratuito com Brevo no Render Free

A Brevo oferece envio de e-mails transacionais no plano gratuito, com limite publicado de 300 envios por dia. A API usa HTTPS, então não depende de conexão SMTP de saída do Render.

## Configurar a conta Brevo

1. Crie uma conta gratuita em Brevo.
2. Em **Settings > Senders, Domains, IPs > Senders**, adicione o seu endereço Gmail como remetente e confirme o código que a Brevo envia para esse Gmail.
3. Em **Settings > SMTP & API > API keys**, crie e copie uma API key.
4. O Gmail não pode ser autenticado como domínio. A Brevo pode substituir o remetente Gmail por um endereço do domínio de envio dela; os destinatários podem ver esse remetente Brevo. Não é preciso comprar domínio para testar este caminho.

## Variáveis no Render

No serviço do backend, em **Environment**, configure:

```text
MAIL_ENABLED=true
MAIL_PROVIDER=brevo
MAIL_FROM=SEU_GMAIL@gmail.com
BREVO_API_KEY=xkeysib-SUA_CHAVE
```

Depois salve e faça deploy. As variáveis SMTP e `RESEND_API_KEY` não são usadas com `MAIL_PROVIDER=brevo`.

A API key é segredo do backend. Não a coloque no frontend, em variáveis `VITE_*` ou no Git.

## Limites e entrega

O nível gratuito publicado pela Brevo permite 300 envios por dia, incluindo e-mails transacionais. A Brevo exige que o remetente esteja registado/verificado. Sem autenticação do teu próprio domínio, o endereço exibido pode ser substituído pela Brevo e a entrega pode ter menor reputação; alguns destinatários podem ver o e-mail em Spam.

Referências oficiais:
- https://help.brevo.com/hc/en-us/articles/208589409-About-Brevo-s-pricing-plans
- https://help.brevo.com/hc/en-us/articles/208836149-Create-a-new-sender-From-name-and-From-email
- https://help.brevo.com/hc/en-us/articles/14925263522578-Comply-with-Gmail-Yahoo-and-Microsoft-s-requirements-for-email-senders
- https://developers.brevo.com/reference/send-transac-email