# Widget Notícias

Widget Android que mostra o estado da última edição do artefato "Notícias" e abre o artefato com um toque.

## Estados

| Estado | Quando |
|---|---|
| Disponível | Há uma edição que ainda não foi aberta |
| Lida | A última edição foi aberta pelo widget ou marcada no círculo |
| Em criação | A rotina avisou que começou uma edição nova (limite de 40 minutos) |

## Arquivos

- `estado.json`: estado gravado pelas rotinas. Não guarda manchetes nem links.
- `app/`: código do aplicativo (Java, sem bibliotecas externas). Android 8 ou mais novo.
- `compilar.sh`: gera o APK sem assinatura.

## Compilar

O script usa, em uma pasta indicada por `FERRAMENTAS`:

- `aapt2`, extraído de `com.android.tools.build:aapt2:8.13.2-14304508` (classificador `linux`)
- `r8.jar`, de `com.android.tools:r8` 8.x
- `android-all-15-robolectric-12650502.jar`, de `org.robolectric:android-all`

```
FERRAMENTAS=/caminho/ferramentas SAIDA=/caminho/saida ./compilar.sh
```

O APK precisa ser assinado sempre com a mesma chave. A chave não fica neste repositório.
