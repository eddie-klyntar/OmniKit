package com.example.domain

import kotlin.random.Random

data class LanguagePack(
  val code: String,
  val name: String,
  val nativeName: String,
  val words: List<String>,
  val sentenceEnd: String = ".",
)

enum class LoremUnit(val label: String) {
  PARAGRAPHS("Paragraphs"),
  SENTENCES("Sentences"),
  WORDS("Words"),
}

object LoremIpsumDataset {
  private val sharedTechWords = listOf(
    "lorem", "ipsum", "dolor", "sit", "amet", "consectetur", "adipiscing", "elit", "sed", "do",
    "eiusmod", "tempor", "incididunt", "ut", "labore", "et", "dolore", "magna", "aliqua",
    "enim", "minim", "veniam", "quis", "nostrud", "exercitation", "ullamco", "laboris", "nisi",
  )

  private fun pack(code: String, name: String, nativeName: String, csv: String, end: String = ".") =
    LanguagePack(code, name, nativeName, csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }, end)

  val languages: List<LanguagePack> = listOf(
    pack("en", "English", "English", "horizon,clarity,notebook,morning,river,garden,compass,lantern,bridge,pattern,quiet,signal,window,marble,cedar,journey,library,method,structure,balance,craft,anchor,canvas,paper,stone,meadow,shadow,breeze,harbor,ember"),
    pack("hi", "Hindi", "हिन्दी", "सवेरा,किताब,नदी,बगीचा,आकाश,रोशनी,संगीत,सफर,कागज,कलम,समय,विचार,शांत,प्रकृति,सपना,मित्र,कहानी,शहर,गांव,पहाड़,बादल,समुद्र,फूल,हवा,संतुलन,रास्ता,आशा,रंग,चित्र,ध्वनि", "।"),
    pack("bn", "Bengali", "বাংলা", "সকাল,নদী,বই,আকাশ,আলো,বাগান,সময়,ভাবনা,শান্তি,পথ,গল্প,বন্ধু,বাতাস,ফুল,পাহাড়,মেঘ,সমুদ্র,ছবি,সুর,রঙ,কাগজ,কলম,স্বপ্ন,শহর,গ্রাম,ছায়া,আশা,ভোর,পাখি,তারা", "।"),
    pack("pa", "Punjabi", "ਪੰਜਾਬੀ", "ਸਵੇਰ,ਕਿਤਾਬ,ਨਦੀ,ਬਾਗ਼,ਅਸਮਾਨ,ਰੋਸ਼ਨੀ,ਸੰਗੀਤ,ਸਫ਼ਰ,ਕਾਗਜ਼,ਕਲਮ,ਸਮਾਂ,ਵਿਚਾਰ,ਸ਼ਾਂਤੀ,ਕੁਦਰਤ,ਸੁਪਨਾ,ਦੋਸਤ,ਕਹਾਣੀ,ਸ਼ਹਿਰ,ਪਿੰਡ,ਪਹਾੜ,ਬੱਦਲ,ਸਮੁੰਦਰ,ਫੁੱਲ,ਹਵਾ,ਰਾਹ,ਉਮੀਦ,ਰੰਗ,ਤਸਵੀਰ,ਧੁਨ,ਚਾਨਣ", "।"),
    pack("mr", "Marathi", "मराठी", "सकाळ,पुस्तक,नदी,बाग,आकाश,प्रकाश,संगीत,प्रवास,कागद,लेखणी,वेळ,विचार,शांतता,निसर्ग,स्वप्न,मित्र,कथा,शहर,गाव,डोंगर,ढग,समुद्र,फूल,वारा,वाट,आशा,रंग,चित्र,नाद,संतुलन", "।"),
    pack("gu", "Gujarati", "ગુજરાતી", "સવાર,પુસ્તક,નદી,બગીચો,આકાશ,પ્રકાશ,સંગીત,પ્રવાસ,કાગળ,કલમ,સમય,વિચાર,શાંતિ,કુદરત,સપનું,મિત્ર,વાર્તા,શહેર,ગામ,પર્વત,વાદળ,સમુદ્ર,ફૂલ,પવન,રસ્તો,આશા,રંગ,ચિત્ર,સૂર,સંતુલન", "."),
    pack("ur", "Urdu", "اردو", "صبح,کتاب,دریا,باغ,آسمان,روشنی,موسیقی,سفر,کاغذ,قلم,وقت,خیال,سکون,فطرت,خواب,دوست,کہانی,شہر,گاؤں,پہاڑ,بادل,سمندر,پھول,ہوا,راستہ,امید,رنگ,تصویر,آواز,توازن", "۔"),
    pack("ta", "Tamil", "தமிழ்", "காலை,புத்தகம்,ஆறு,தோட்டம்,வானம்,ஒளி,இசை,பயணம்,காகிதம்,எழுதுகோல்,நேரம்,சிந்தனை,அமைதி,இயற்கை,கனவு,நண்பன்,கதை,நகரம்,கிராமம்,மலை,மேகம்,கடல்,மலர்,காற்று,பாதை,நம்பிக்கை,நிறம்,ஓவியம்,ஒலி,சமநிலை"),
    pack("te", "Telugu", "తెలుగు", "ఉదయం,పుస్తకం,నది,తోట,ఆకాశం,వెలుగు,సంగీతం,ప్రయాణం,కాగితం,కలం,సమయం,ఆలోచన,శాంతి,ప్రకృతి,కల,స్నేహితుడు,కథ,నగరం,గ్రామం,కొండ,మేఘం,సముద్రం,పువ్వు,గాలి,దారి,ఆశ,రంగు,చిత్రం,స్వరం,సమతుల్యత"),
    pack("kn", "Kannada", "ಕನ್ನಡ", "ಬೆಳಗ್ಗೆ,ಪುಸ್ತಕ,ನದಿ,ತೋಟ,ಆಕಾಶ,ಬೆಳಕು,ಸಂಗೀತ,ಪ್ರಯಾಣ,ಕಾಗದ,ಲೇಖನಿ,ಸಮಯ,ಆಲೋಚನೆ,ಶಾಂತಿ,ಪ್ರಕೃತಿ,ಕನಸು,ಸ್ನೇಹಿತ,ಕಥೆ,ನಗರ,ಗ್ರಾಮ,ಬೆಟ್ಟ,ಮೋಡ,ಸಮುದ್ರ,ಹೂವು,ಗಾಳಿ,ದಾರಿ,ಭರವಸೆ,ಬಣ್ಣ,ಚಿತ್ರ,ಧ್ವನಿ,ಸಮತೋಲನ"),
    pack("ml", "Malayalam", "മലയാളം", "പ്രഭാതം,പുസ്തകം,നദി,തോട്ടം,ആകാശം,വെളിച്ചം,സംഗീതം,യാത്ര,കടലാസ്,തൂലിക,സമയം,ചിന്ത,ശാന്തി,പ്രകൃതി,സ്വപ്നം,സുഹൃത്ത്,കഥ,നഗരം,ഗ്രാമം,മല,മേഘം,കടൽ,പൂവ്,കാറ്റ്,വഴി,പ്രതീക്ഷ,നിറം,ചിത്രം,ശബ്ദം,സന്തുലനം"),
    pack("or", "Odia", "ଓଡ଼ିଆ", "ସକାଳ,ବହି,ନଦୀ,ବଗିଚା,ଆକାଶ,ଆଲୋକ,ସଂଗୀତ,ଯାତ୍ରା,କାଗଜ,କଲମ,ସମୟ,ଭାବନା,ଶାନ୍ତି,ପ୍ରକୃତି,ସ୍ୱପ୍ନ,ବନ୍ଧୁ,କାହାଣୀ,ସହର,ଗାଁ,ପାହାଡ଼,ମେଘ,ସମୁଦ୍ର,ଫୁଲ,ପବନ,ରାସ୍ତା,ଆଶା,ରଙ୍ଗ,ଚିତ୍ର,ସ୍ୱର,ସନ୍ତୁଳନ", "।"),
    pack("as", "Assamese", "অসমীয়া", "পুৱা,কিতাপ,নদী,বাগিচা,আকাশ,পোহৰ,সংগীত,যাত্ৰা,কাগজ,কলম,সময়,চিন্তা,শান্তি,প্ৰকৃতি,সপোন,বন্ধু,সাধু,চহৰ,গাঁও,পাহাৰ,মেঘ,সাগৰ,ফুল,বতাহ,বাট,আশা,ৰং,ছবি,সুৰ,ভাৰসাম্য", "।"),
    pack("ne", "Nepali", "नेपाली", "बिहान,किताब,नदी,बगैंचा,आकाश,उज्यालो,संगीत,यात्रा,कागज,कलम,समय,विचार,शान्ति,प्रकृति,सपना,साथी,कथा,शहर,गाउँ,पहाड,बादल,समुद्र,फूल,हावा,बाटो,आशा,रंग,चित्र,ध्वनि,सन्तुलन", "।"),
    pack("ar", "Arabic", "العربية", "صباح,كتاب,نهر,حديقة,سماء,نور,موسيقى,رحلة,ورق,قلم,وقت,فكرة,هدوء,طبيعة,حلم,صديق,قصة,مدينة,قرية,جبل,سحاب,بحر,زهرة,نسيم,طريق,أمل,لون,لوحة,صوت,توازن"),
    pack("fa", "Persian", "فارسی", "صبح,کتاب,رودخانه,باغ,آسمان,نور,موسیقی,سفر,کاغذ,قلم,زمان,اندیشه,آرامش,طبیعت,رویا,دوست,داستان,شهر,روستا,کوه,ابر,دریا,گل,نسیم,راه,امید,رنگ,تصویر,آوا,تعادل"),
    pack("he", "Hebrew", "עברית", "בוקר,ספר,נהר,גן,שמיים,אור,מוזיקה,מסע,נייר,עט,זמן,מחשבה,שקט,טבע,חלום,חבר,סיפור,עיר,כפר,הר,ענן,ים,פרח,רוח,דרך,תקווה,צבע,תמונה,צליל,איזון"),
    pack("tr", "Turkish", "Türkçe", "sabah,kitap,nehir,bahçe,gökyüzü,ışık,müzik,yolculuk,kağıt,kalem,zaman,düşünce,huzur,doğa,rüya,arkadaş,hikaye,şehir,köy,dağ,bulut,deniz,çiçek,rüzgar,yol,umut,renk,resim,ses,denge"),
    pack("fr", "French", "Français", "matin,livre,rivière,jardin,ciel,lumière,musique,voyage,papier,plume,temps,pensée,calme,nature,rêve,ami,histoire,ville,village,montagne,nuage,mer,fleur,brise,chemin,espoir,couleur,image,son,équilibre"),
    pack("de", "German", "Deutsch", "Morgen,Buch,Fluss,Garten,Himmel,Licht,Musik,Reise,Papier,Feder,Zeit,Gedanke,Ruhe,Natur,Traum,Freund,Geschichte,Stadt,Dorf,Berg,Wolke,Meer,Blume,Brise,Weg,Hoffnung,Farbe,Bild,Klang,Gleichgewicht"),
    pack("es", "Spanish", "Español", "mañana,libro,río,jardín,cielo,luz,música,viaje,papel,pluma,tiempo,pensamiento,calma,naturaleza,sueño,amigo,historia,ciudad,pueblo,montaña,nube,mar,flor,brisa,camino,esperanza,color,imagen,sonido,equilibrio"),
    pack("pt", "Portuguese", "Português", "manhã,livro,rio,jardim,céu,luz,música,viagem,papel,caneta,tempo,pensamento,calma,natureza,sonho,amigo,história,cidade,vila,montanha,nuvem,mar,flor,brisa,caminho,esperança,cor,imagem,som,equilíbrio"),
    pack("it", "Italian", "Italiano", "mattina,libro,fiume,giardino,cielo,luce,musica,viaggio,carta,penna,tempo,pensiero,calma,natura,sogno,amico,storia,città,villaggio,montagna,nuvola,mare,fiore,brezza,sentiero,speranza,colore,immagine,suono,equilibrio"),
    pack("nl", "Dutch", "Nederlands", "ochtend,boek,rivier,tuin,hemel,licht,muziek,reis,papier,pen,tijd,gedachte,rust,natuur,droom,vriend,verhaal,stad,dorp,berg,wolk,zee,bloem,bries,pad,hoop,kleur,beeld,klank,balans"),
    pack("sv", "Swedish", "Svenska", "morgon,bok,flod,trädgård,himmel,ljus,musik,resa,papper,penna,tid,tanke,lugn,natur,dröm,vän,berättelse,stad,by,berg,moln,hav,blomma,bris,stig,hopp,färg,bild,ljud,balans"),
    pack("no", "Norwegian", "Norsk", "morgen,bok,elv,hage,himmel,lys,musikk,reise,papir,penn,tid,tanke,ro,natur,drøm,venn,historie,by,landsby,fjell,sky,hav,blomst,bris,sti,håp,farge,bilde,lyd,balanse"),
    pack("da", "Danish", "Dansk", "morgen,bog,flod,have,himmel,lys,musik,rejse,papir,pen,tid,tanke,ro,natur,drøm,ven,historie,by,landsby,bjerg,sky,hav,blomst,brise,sti,håb,farve,billede,lyd,balance"),
    pack("fi", "Finnish", "Suomi", "aamu,kirja,joki,puutarha,taivas,valo,musiikki,matka,paperi,kynä,aika,ajatus,rauha,luonto,unelma,ystävä,tarina,kaupunki,kylä,vuori,pilvi,meri,kukka,tuuli,polku,toivo,väri,kuva,ääni,tasapaino"),
    pack("pl", "Polish", "Polski", "poranek,książka,rzeka,ogród,niebo,światło,muzyka,podróż,papier,pióro,czas,myśl,spokój,natura,marzenie,przyjaciel,historia,miasto,wieś,góra,chmura,morze,kwiat,wiatr,droga,nadzieja,kolor,obraz,dźwięk,równowaga"),
    pack("cs", "Czech", "Čeština", "ráno,kniha,řeka,zahrada,nebe,světlo,hudba,cesta,papír,pero,čas,myšlenka,klid,příroda,sen,přítel,příběh,město,vesnice,hora,mrak,moře,květ,vánek,stezka,naděje,barva,obraz,zvuk,rovnováha"),
    pack("sk", "Slovak", "Slovenčina", "ráno,kniha,rieka,záhrada,nebo,svetlo,hudba,cesta,papier,pero,čas,myšlienka,pokoj,príroda,sen,priateľ,príbeh,mesto,dedina,hora,oblak,more,kvet,vánok,chodník,nádej,farba,obraz,zvuk,rovnováha"),
    pack("hu", "Hungarian", "Magyar", "reggel,könyv,folyó,kert,égbolt,fény,zene,utazás,papír,toll,idő,gondolat,nyugalom,természet,álom,barát,történet,város,falu,hegy,felhő,tenger,virág,szellő,ösvény,remény,szín,kép,hang,egyensúly"),
    pack("ro", "Romanian", "Română", "dimineață,carte,râu,grădină,cer,lumină,muzică,călătorie,hârtie,stilou,timp,gând,liniște,natură,vis,prieten,poveste,oraș,sat,munte,nor,mare,floare,adiere,drum,speranță,culoare,imagine,sunet,echilibru"),
    pack("bg", "Bulgarian", "Български", "сутрин,книга,река,градина,небе,светлина,музика,пътуване,хартия,писалка,време,мисъл,спокойствие,природа,мечта,приятел,история,град,село,планина,облак,море,цвете,вятър,път,надежда,цвят,картина,звук,равновесие"),
    pack("el", "Greek", "Ελληνικά", "πρωί,βιβλίο,ποτάμι,κήπος,ουρανός,φως,μουσική,ταξίδι,χαρτί,στυλό,χρόνος,σκέψη,γαλήνη,φύση,όνειρο,φίλος,ιστορία,πόλη,χωριό,βουνό,σύννεφο,θάλασσα,λουλούδι,αύρα,μονοπάτι,ελπίδα,χρώμα,εικόνα,ήχος,ισορροπία"),
    pack("uk", "Ukrainian", "Українська", "ранок,книга,річка,сад,небо,світло,музика,подорож,папір,перо,час,думка,спокій,природа,мрія,друг,історія,місто,село,гора,хмара,море,квітка,вітер,шлях,надія,колір,образ,звук,рівновага"),
    pack("ru", "Russian", "Русский", "утро,книга,река,сад,небо,свет,музыка,путешествие,бумага,перо,время,мысль,покой,природа,мечта,друг,история,город,деревня,гора,облако,море,цветок,ветер,путь,надежда,цвет,образ,звук,равновесие"),
    pack("sr", "Serbian", "Српски", "јутро,књига,река,башта,небо,светло,музика,путовање,папир,перо,време,мисао,мир,природа,сан,пријатељ,прича,град,село,планина,облак,море,цвет,ветар,пут,нада,боја,слика,звук,равнотежа"),
    pack("hr", "Croatian", "Hrvatski", "jutro,knjiga,rijeka,vrt,nebo,svjetlo,glazba,putovanje,papir,olovka,vrijeme,misao,mir,priroda,san,prijatelj,priča,grad,selo,planina,oblak,more,cvijet,povjetarac,put,nada,boja,slika,zvuk,ravnoteža"),
    pack("lt", "Lithuanian", "Lietuvių", "rytas,knyga,upė,sodas,dangus,šviesa,muzika,kelionė,popierius,plunksna,laikas,mintis,ramybė,gamta,svajonė,draugas,istorija,miestas,kaimas,kalnas,debesis,jūra,gėlė,vėjas,takas,viltis,spalva,vaizdas,garsas,pusiausvyra"),
    pack("lv", "Latvian", "Latviešu", "rīts,grāmata,upe,dārzs,debesis,gaisma,mūzika,ceļojums,papīrs,spalva,laiks,doma,miers,daba,sapnis,draugs,stāsts,pilsēta,ciems,kalns,mākonis,jūra,zieds,vējš,ceļš,cerība,krāsa,attēls,skaņa,līdzsvars"),
    pack("et", "Estonian", "Eesti", "hommik,raamat,jõgi,aed,taevas,valgus,muusika,teekond,paber,sulg,aeg,mõte,rahu,loodus,unistus,sõber,lugu,linn,küla,mägi,pilv,meri,lill,tuul,rada,lootus,värv,pilt,heli,tasakaal"),
    pack("ga", "Irish", "Gaeilge", "maidin,leabhar,abhainn,gairdín,spéir,solas,ceol,turas,páipéar,peann,am,smaoineamh,suaimhneas,dúlra,brionglóid,cara,scéal,cathair,sráidbhaile,sliabh,scamall,muir,bláth,gaoth,cosán,dóchas,dath,íomhá,fuaim,cothromaíocht"),
    pack("cy", "Welsh", "Cymraeg", "bore,llyfr,afon,gardd,awyr,golau,cerddoriaeth,taith,papur,pin,amser,meddwl,llonyddwch,natur,breuddwyd,ffrind,stori,dinas,pentref,mynydd,cwmwl,môr,blodyn,awel,llwybr,gobaith,lliw,delwedd,sain,cydbwysedd"),
    pack("ja", "Japanese", "日本語", "朝,本,川,庭,空,光,音楽,旅,紙,ペン,時間,思考,静けさ,自然,夢,友達,物語,街,村,山,雲,海,花,風,道,希望,色,絵,音,調和", "。"),
    pack("ko", "Korean", "한국어", "아침,책,강,정원,하늘,빛,음악,여행,종이,펜,시간,생각,평온,자연,꿈,친구,이야기,도시,마을,산,구름,바다,꽃,바람,길,희망,색,그림,소리,균형"),
    pack("zh-CN", "Simplified Chinese", "简体中文", "清晨,书本,河流,花园,天空,光芒,音乐,旅程,纸张,钢笔,时间,思绪,宁静,自然,梦想,朋友,故事,城市,村庄,山峰,云朵,大海,花朵,微风,道路,希望,色彩,画面,声音,平衡", "。"),
    pack("zh-TW", "Traditional Chinese", "繁體中文", "清晨,書本,河流,花園,天空,光芒,音樂,旅程,紙張,鋼筆,時間,思緒,寧靜,自然,夢想,朋友,故事,城市,村莊,山峰,雲朵,大海,花朵,微風,道路,希望,色彩,畫面,聲音,平衡", "。"),
    pack("th", "Thai", "ไทย", "เช้า,หนังสือ,แม่น้ำ,สวน,ท้องฟ้า,แสง,ดนตรี,การเดินทาง,กระดาษ,ปากกา,เวลา,ความคิด,ความสงบ,ธรรมชาติ,ความฝัน,เพื่อน,เรื่องราว,เมือง,หมู่บ้าน,ภูเขา,เมฆ,ทะเล,ดอกไม้,สายลม,เส้นทาง,ความหวัง,สีสัน,ภาพ,เสียง,สมดุล", ""),
    pack("vi", "Vietnamese", "Tiếng Việt", "buổi sáng,cuốn sách,dòng sông,khu vườn,bầu trời,ánh sáng,âm nhạc,hành trình,trang giấy,cây bút,thời gian,suy nghĩ,bình yên,thiên nhiên,giấc mơ,người bạn,câu chuyện,thành phố,ngôi làng,ngọn núi,đám mây,biển cả,bông hoa,làn gió,con đường,hy vọng,màu sắc,bức tranh,âm thanh,cân bằng"),
    pack("id", "Indonesian", "Bahasa Indonesia", "pagi,buku,sungai,taman,langit,cahaya,musik,perjalanan,kertas,pena,waktu,pikiran,ketenangan,alam,mimpi,sahabat,cerita,kota,desa,gunung,awan,laut,bunga,angin,jalan,harapan,warna,gambar,suara,keseimbangan"),
    pack("ms", "Malay", "Bahasa Melayu", "pagi,buku,sungai,taman,langit,cahaya,muzik,perjalanan,kertas,pena,masa,fikiran,ketenangan,alam,impian,sahabat,cerita,bandar,kampung,gunung,awan,lautan,bunga,angin,laluan,harapan,warna,imej,bunyi,keseimbangan"),
    pack("tl", "Filipino", "Filipino", "umaga,aklat,ilog,hardin,langit,liwanag,musika,paglalakbay,papel,panulat,oras,kaisipan,katahimikan,kalikasan,pangarap,kaibigan,kuwento,lungsod,nayon,bundok,ulap,dagat,bulaklak,hangin,landas,pag-asa,kulay,larawan,tunog,balanse"),
    pack("sw", "Swahili", "Kiswahili", "asubuhi,kitabu,mto,bustani,anga,mwanga,muziki,safari,karatasi,kalamu,wakati,wazo,utulivu,asili,ndoto,rafiki,hadithi,mji,kijiji,mlima,wingu,bahari,ua,upepo,njia,tumaini,rangi,picha,sauti,usawa"),
    pack("zu", "Zulu", "isiZulu", "ekuseni,incwadi,umfula,ingadi,isibhakabhaka,ukukhanya,umculo,uhambo,iphepha,ipeni,isikhathi,umcabango,ukuthula,imvelo,iphupho,umngani,indaba,idolobha,umuzi,intaba,ifu,ulwandle,imbali,umoya,indlela,ithemba,umbala,isithombe,umsindo,ibhalansi"),
    pack("af", "Afrikaans", "Afrikaans", "oggend,boek,rivier,tuin,hemel,lig,musiek,reis,papier,pen,tyd,gedagte,rus,natuur,droom,vriend,storie,stad,dorp,berg,wolk,see,blom,bries,pad,hoop,kleur,beeld,klank,balans"),
    pack("la", "Latin (Classic Lorem)", "Latina", sharedTechWords.joinToString(",")),
  )

  fun generate(
    languageCode: String,
    unit: LoremUnit,
    count: Int,
    longParagraphs: Boolean,
    includeHeadings: Boolean,
    seed: Int = Random.nextInt(),
  ): String {
    val pack = languages.firstOrNull { it.code == languageCode } ?: languages.first()
    val rng = Random(seed)
    val n = count.coerceIn(1, 50)
    val noSpaces = pack.code in setOf("ja", "zh-CN", "zh-TW", "th")
    val joiner = if (noSpaces) "" else " "

    fun makeSentence(minW: Int, maxW: Int): String {
      val len = rng.nextInt(minW, maxW + 1)
      val picked = (0 until len).map { pack.words[rng.nextInt(pack.words.size)] }
      val raw = picked.joinToString(joiner)
      val cap = raw.replaceFirstChar { it.uppercase() }
      return if (pack.sentenceEnd.isEmpty()) cap else "$cap${pack.sentenceEnd}"
    }

    fun makeHeading(): String {
      val w1 = pack.words[rng.nextInt(pack.words.size)].replaceFirstChar { it.uppercase() }
      val w2 = pack.words[rng.nextInt(pack.words.size)]
      return "$w1$joiner$w2"
    }

    return when (unit) {
      LoremUnit.WORDS -> {
        val list = (0 until n).map { pack.words[rng.nextInt(pack.words.size)] }
        list.joinToString(joiner).replaceFirstChar { it.uppercase() } + pack.sentenceEnd
      }
      LoremUnit.SENTENCES -> {
        (0 until n).joinToString(if (noSpaces) "" else " ") { makeSentence(6, 13) }
      }
      LoremUnit.PARAGRAPHS -> {
        val sentRange = if (longParagraphs) 5..8 else 2..4
        (0 until n).joinToString("\n\n") { idx ->
          val sCount = rng.nextInt(sentRange.first, sentRange.last + 1)
          val body = (0 until sCount).joinToString(if (noSpaces) "" else " ") { makeSentence(6, 14) }
          if (includeHeadings) "${makeHeading()}\n$body" else body
        }
      }
    }
  }
}
