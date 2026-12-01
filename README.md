# Pegadinha App

App Android simples para brincar com amigos: quem **cria a sala** escolhe um
vídeo/meme e dispara; quem **entra na sala** recebe o vídeo em um pop-up por
cima da tela. Os dois lados usam o **mesmo APK** — cada pessoa só escolhe seu
papel ao abrir o app.

> Importante: isso só funciona se a pessoa instalar o app e conceder a
> permissão "Exibir sobre outros apps" manualmente — o Android não deixa
> conceder isso escondido. Use só com gente que sabe que está participando
> da brincadeira.

## O que falta você configurar antes de buildar

### 1. Criar um projeto Firebase (gratuito)
1. Acesse https://console.firebase.google.com e crie um projeto novo.
2. Dentro do projeto, vá em **Build → Realtime Database** e crie um banco
   (pode começar em modo de teste).
3. Nas regras do Realtime Database, para testes, pode deixar:
   ```json
   {
     "rules": {
       ".read": true,
       ".write": true
     }
   }
   ```
   (Isso é aberto demais para produção, mas é o suficiente para uma
   brincadeira entre amigos. Depois dá pra restringir.)
4. Ainda no console, clique em **Adicionar app → Android**, use o pacote
   `com.example.pegadinha` (o mesmo definido em `app/build.gradle`).
5. Baixe o arquivo `google-services.json` gerado e coloque dentro da pasta
   `app/` deste projeto (mesmo nível do `build.gradle` do app). **Esse
   arquivo não está incluído aqui** porque é específico da sua conta
   Firebase.

### 2. Adicionar os vídeos
Coloque seus arquivos `.mp4` dentro de `app/src/main/res/raw/`, com nomes
simples (`meme1.mp4`, `meme2.mp4`, etc). Veja o arquivo
`COLOQUE_SEUS_VIDEOS_AQUI.txt` que já está nessa pasta. Se mudar os nomes,
ajuste também a lista `videos` em `CreateRoomActivity.kt`.

### 3. Subir para o GitHub
No seu repositório, use **Add file → Upload files**, arraste toda a
estrutura de pastas deste projeto (mantendo os caminhos) e dê commit.

### 4. Build automático
O workflow em `.github/workflows/build.yml` builda o APK sozinho a cada
push na branch `main`. Depois do commit:
1. Vá na aba **Actions** do repositório.
2. Espere o workflow "Build APK" terminar (ícone verde).
3. Entre nele e baixe o artifact **app-debug** — é um `.zip` contendo o
   `app-debug.apk`.

### 5. Instalar nos celulares
Envie o `.apk` pra cada celular (WhatsApp, Drive, etc) e instale
manualmente (é preciso permitir "instalar de fontes desconhecidas" no
Android, já que não veio da Play Store).

## Como usar
- Quem vai **mandar** a pegadinha: abre o app → "Criar sala (controlar)" →
  compartilha o código gerado com o amigo.
- Quem vai **receber**: abre o app → "Entrar em sala (receber)" → digita o
  código → concede a permissão de overlay quando o Android pedir.
- A partir daí, toda vez que o controlador tocar em um vídeo da lista, ele
  aparece em tela cheia no celular do amigo e fecha sozinho ao terminar.

## Estrutura do projeto
```
app/
  src/main/java/com/example/pegadinha/
    MainActivity.kt          -> tela inicial (criar ou entrar em sala)
    CreateRoomActivity.kt     -> gera código e dispara vídeos
    JoinRoomActivity.kt       -> entra na sala, pede permissão, escuta comandos
    PrankOverlayService.kt    -> mostra o vídeo em pop-up e fecha sozinho
  src/main/res/
    layout/                   -> telas em XML
    raw/                      -> onde ficam os vídeos .mp4
.github/workflows/build.yml  -> build automático do APK
```
