# Ciclocròs 2026–27

## Versió 2.2

L’app comprova les revisions de GitHub cada cop que entra en primer pla, igual que la 2.1. Si no hi ha connexió, conserva les dades i els favorits locals.

Les fitxes de corredors i les notícies poden incorporar fotografies externes mitjançant URL HTTPS directes. Les imatges es carreguen de manera asíncrona quan són visibles, es guarden temporalment a la memòria i mostren una alternativa si no es poden obrir; la imatge no forma part del paquet de dades. Els servidors externs reben les peticions d'imatge del dispositiu.

A `data/riders.json` i `data/news.json` els camps següents són opcionals i no canvien l’esquema 1:

- `imageUrl`: URL HTTPS directa a una imatge (preferiblement una miniatura estàtica JPEG/PNG/WebP de menys de 4 MB, sense redireccions).
- `imageSource`: URL HTTPS de la pàgina de la fotografia o font que acredita els drets de reutilització.
- `imageAuthor`: atribució de l’autoria.
- `imageLicense`: nom de la llicència o permís explícit de reutilització.
- `imageLicenseUrl`: enllaç HTTPS de la llicència, quan correspongui.

Calen els quatre primers camps perquè l’app mostri la fotografia remota; una referència incorrecta o absent no impedeix importar les altres dades. Verifica la identitat del corredor, l'origen, l'autor i els drets. Prioritza Wikimedia Commons i les fonts amb permís explícit de reutilització; no extreguis imatges indiscriminadament de les notícies.

## Versió 2.1

La portada incorpora la primera il·lustració Sprint en PNG transparent. La data té prioritat a les notícies d’inici i la categoria escollida desempata les del mateix dia.

La revisió 7 del 20 de desembre inclou 950 resultats, 320 ciclistes, 18 notícies i els horaris de Hofstade, Loenhout i Heusden-Zolder. A Anvers s’han inclòs les dues actes amb els abandonaments i les generals oficials de la quarta jornada. S’ha prioritzat el PDF de cronometratge sobre el resum web quan hi ha diferències. La cobertura de Koksijde en aquesta revisió és el podi femení. Les llistes de l’X²O recullen els noms anunciats a la prèvia de l’organitzador.

La revisió 6 afegeix les prèvies de Gavere i Namur. A Configuració prem «Desa i actualitza» per comprovar les dades ara. La branca main executa una prova de sincronització real amb CX_TEST_REPO després de verificar els fitxers públics.

## Versió 2.0 · Sprint

La categoria inicial és l’elit masculina i es pot canviar a Configuració. El calendari se situa a la propera cursa i permet retrocedir. A Resultats es pot tocar la variació de posició per veure l’evolució. Per comparar dos esportistes de la mateixa categoria, ves a Corredors → Comparador i toca els noms. L’estrella de la capçalera obre els favorits.

La revisió 5 inclou 780 resultats de 24 sortides, 263 ciclistes, 161 registres de general, 10 notícies i els podis mundials d’elit de Liévin i Hulst. Les inscripcions d’Anvers i Koksijde només inclouen les coincidències identificades amb la base local. Les llistes són parcials. Una inscripció no garanteix la sortida. Els equips reflecteixen les actes consultades. Vegeu [crèdits](CREDITS.md).

Els avisos són opcionals. Android pot retardar els recordatoris. Els avisos de novetats requereixen que arribi una revisió nova. Les consultes meteorològiques envien el municipi de la cursa a Open-Meteo a petició de l’usuari. Les dades desades es poden consultar sense connexió.

### Fitxers opcionals de la revisió 5

| Fitxer JSON | Contingut |
|---|---|
| news | id, date, tag, title, body i referències opcionals race i people |
| broadcasts | id de sortida, platform, region, time de retransmissió a Madrid i watch |
| circuits | id de la cita, terrain i, si es coneixen, previous, map, lap i climb |
| teams | id, name i members derivats dels corredors |
| archive | id, season, place, cat i podium en ordre |

Els registres editorials porten url, checked i status. Per importar manualment, selecciona import.json a Configuració. Per revisar fonts RSS o Atom permeses, defineix CX_RSS a les variables d’Actions amb les URL HTTPS separades per espais. El flux genera candidats.json dues vegades al dia. Sense aquesta variable resta inactiu. Revisa els enllaços, redacta un resum propi a news.json i segueix els passos de publicació. El procés no republica articles automàticament.

## Historial de versions

## Versió 1.3 · Sprint

El disseny Sprint s’aplica a totes les pantalles. El mode inicial és fosc si encara no s’ha desat una preferència. A Configuració pots seleccionar Sistema, Clar o Fosc. Les fitxes comencen en Sprint en actualitzar la versió 1.2. La paleta conserva els altres tres estils opcionals.

La portada agrupa les sortides pendents d’una mateixa cita i dia. Cada horari obre la seva cursa i cada estrella la desa de manera independent. El compte enrere correspon a la primera sortida pendent amb hora coneguda si és la primera de la llista. El calendari mostra primer les proves properes i la cerca de corredors admet també equips. La revisió de dades continua sent la 3.

## Versió 1.2

Les fitxes mostren les curses disputades, resultats filtrables, classificacions de cada circuit, agenda i fonts. Toca la paleta per alternar entre Sprint, Revista, Ritme i Club. La preferència es desa al dispositiu. Cada barra de Ritme obre una de les darreres vuit curses, de més antiga a més nova. Les posicions més bones tenen barres més altes.

A riders.json el camp opcional birth admet una data ISO completa o només quatre xifres per a l’any. Si és present cal birthUrl amb la font HTTPS. Amb l’any sol no es calcula cap edat. La verificació es registra a checked. El camp team identifica l’equip o club segons l’acta consultada. No acredita que el contracte continuï vigent. Els recomptes utilitzen els resultats coneguts.

Les propostes de disseny i les captures es conserven a la còpia local del projecte.

## Versió 1.1

Instal·la l’APK damunt la 1.0 per conservar les estrelles. A Inici prem «Classificacions generals» o obre Resultats. Tria el circuit, la categoria i la jornada. Desplaça horitzontalment els botons per trobar més jornades. «Històric de curses» inclou les proves individuals dels campionats. La fitxa del corredor enllaça les generals on figura.

El paquet 2 inclou 780 resultats de 24 sortides, 261 corredors i 161 files de generals actuals. Els llistats de cursa són parcials. Les generalitzacions sobre absències, abandonaments i participacions futures no es poden deduir de l'absència d'una fila.

La Copa del Món i el Superprestige tenen tres i cinc jornades respectivament. Les taules actuals segueixen l’ordre publicat. Les anteriors se sumen a partir de les columnes de punts. A la Copa es desempata per millors posicions puntuables i després pel resultat més recent. Al Superprestige es comparteix posició en les reconstruccions empatades. El X²O només té els dos primers després de Hamme-Zogge i tres després de Beringen. Les diferències de Beringen provenen de premsa secundària, sense extrapolar bonificacions. Les actes individuals també indiquen les fonts secundàries com a provisionals. A Middelkerke masculí es prioritzen els tres primers de l'organitzador per la discrepància de deu segons en el temps del vencedor.

Cada general a data/standings.json identifica la darrera sortida amb after. El camp history és una llista de jornades anteriors en ordre cronològic amb after, pos, value, url i status. Hereta la categoria, el corredor i la data de verificació. El camp points conserva els punts obtinguts a cada jornada quan correspon. En publicar una jornada nova cal conservar l’anterior dins history i actualitzar after i la taula actual. No afegeixis posicions de participants sense punts si no apareixen a la classificació de la font.

App Android en català des d’API 26. Kotlin i Material 3 amb Compose. Inici, calendari per categoria, històric i generals, corredors, favorits i configuració amb la roda dentada. Les estrelles es desen per identificador de corredor o sortida. L’agenda combina curses marcades i inscripcions dels seguits.

## Compilació

Amb JDK 21, SDK Android 36, Build Tools 35.0.0 i Node 20 o superior, defineix ANDROID_HOME o sdk.dir a local.properties. Gradle 8.9 i AGP 8.7.3 poden advertir que l’SDK 36 és posterior al que ha provat el connector.

    node publish.cjs --check
    bash gradlew testDebugUnitTest assembleDebug -Prepo=usuari/repositori

A Windows fes servir .\gradlew.bat en lloc de bash gradlew. Resultat a app/build/outputs/apk/debug/app-debug.apk. Sense -Prepo la versió 2.0 apunta a [joemailet7-gif/ciclocros](https://github.com/joemailet7-gif/ciclocros) a la branca main. Es pot triar un altre origen des de Configuració. L’app funciona sense registre. Per a la primera compilació cal accés als dipòsits de dependències si la memòria cau és buida.

## Publicació

1. Crea un repositori públic amb branca main i puja els fitxers del projecte, inclòs el directori data. Exclou local.properties, certificats privats i directoris de compilació. Activa Actions i protegeix main amb revisió i el control verify.
2. En una APK local escriu usuari/repositori a Configuració i prem «Desa i actualitza». Les compilacions d’Actions prenen GITHUB_REPOSITORY automàticament. Per desconnectar l’origen esborra el camp i desa.
3. Per distribuir, crea una clau de signatura privada fora del repositori i conserva’n una còpia segura. Configura els secrets KEYSTORE_BASE64 (magatzem codificat), STORE_PASS, KEY_ALIAS i KEY_PASS. Incrementa versionCode i versionName a app/build.gradle a cada nova APK i puja una etiqueta com v1.0.0. El flux valida, compila, signa i verifica abans de crear la Release. Una APK de depuració té una signatura diferent de la definitiva. Utilitza la mateixa signatura per mantenir les preferències en actualitzar l’app.
4. Per canviar el contingut edita només els JSON de dades necessaris i version.json. Augmenta version i descriu els canvis a changes. Executa node publish.cjs i les proves. Inclou data/manifest.json i import.json en el mateix commit. Obre una sol·licitud de canvis i integra-la a main després de validar. No cal una altra APK. Per revertir contingut publica les dades anteriors amb un número més alt.
5. Per importar sense xarxa, copia import.json al telèfon i obre’l des de Configuració. Només s’accepten paquets complets més nous. L’exemple inclòs coincideix amb la versió inicial i no se sobreescriu a si mateix.

## Contracte de dades

UTF-8 i salts LF. version.json conté schema 1, version enter positiu creixent i changes. El manifest afegeix files amb SHA-256 hexadecimal dels bytes de cada fitxer. import.json reuneix la mateixa capçalera i els arrays. Els exemples reals són a data/. Camps nous opcionals mantenen la compatibilitat. Un canvi incompatible exigeix una nova versió d’esquema i una app compatible.

Cada fila porta url HTTPS de la font, checked en format AAAA-MM-DD i status amb confirmed, provisional o unknown. Omet camps opcionals desconeguts. La data de verificació no és la data de celebració. Revisa manualment actes i comunicats de l’organitzador i respecta les condicions d’ús. L’app no extreu dades dels webs.

| Fitxer | Camps |
|---|---|
| calendar | id estable, league (cup, world, sp, x, eu), place, country i date del primer dia |
| races | id estable, event que referencia calendar, cat F o M, date i opcionals time HH:mm de Madrid, end per a un interval sense hora, circuit, tv, entries com a llista d’identificadors de corredors de la categoria |
| riders | id com a cadena, name, nation, cat i team opcional |
| results | race, rider, pos enter positiu o 0 per abandonament, time i gap opcionals com a text |
| standings | league del circuit, cat, rider, pos i value textual amb la unitat |

No reutilitzis identificadors. Una sortida per categoria i cita. Un resultat per sortida i corredor. Les posicions positives són úniques dins de cada taula. Els resultats disponibles i les estadístiques poden ser parcials. Sense hora exacta la cursa queda pendent fins al final del dia o de l’interval. L’agenda de corredors només utilitza entries, sense inferir presència de resultats anteriors.

## Persistència i verificació

El ViewModel observa StateFlow. Un executor serialitza la càrrega, la importació i les comprovacions en primer pla i amb JobScheduler cada sis hores segons Android. HTTPS a raw.githubusercontent.com, branca main, sense redireccions. Es consulta primer el manifest i només es baixen els arrays si hi ha novetats. La suma detecta fitxers barrejats o malmesos. La confiança depèn de qui controla el repositori. No és una signatura independent. Importa fitxers de confiança. Límit de 12 MB per paquet local.

Room substitueix una instantània en blocs dins una transacció. Les consultes de temporada treballen en memòria. El canvi es comunica després del commit. Les preferències i favorits viuen separats. SyncTest cobreix la validació, la lectura local, el manifest sense canvis, la nova versió i errors simulats de xarxa, integritat i escriptura.

Per comprovar la distribució real, instal·la la mateixa APK en dos dispositius, marca favorits diferents i publica una revisió. Comprova la versió als dos dispositius, força el tancament, activa el mode avió i torna a obrir. Per provar un error en un repositori de proves, publica un manifest superior amb un hash erroni. Comprova que la versió i els favorits es mantenen. Restaura la coherència amb node publish.cjs.
