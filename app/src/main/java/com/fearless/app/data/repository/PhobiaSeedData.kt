package com.fearless.app.data.repository

import com.fearless.app.data.model.Phobia
import com.fearless.app.data.model.PhobiaType
import com.fearless.app.data.model.StimulusLevel
import com.fearless.app.data.model.StimulusVisualKind

object PhobiaSeedData {

    fun getDefaultPhobias(): List<Phobia> {
        return listOf(
            createSpiderPhobia(),
            createSnakePhobia(),
            createDarknessPhobia(),
            createHeightsPhobia(),
            createClaustrophobia(),
            createNeedlePhobia(),
            createBloodPhobia(),
            createFlightPhobia(),
            createDogPhobia()
        )
    }

    private fun createSpiderPhobia(): Phobia {
        return Phobia(
            type = PhobiaType.SPIDER,
            isSelected = true,
            currentLevel = 1,
            progressPercent = 20,
            completedTasksCount = 1,
            initialAssessmentFearScore = 8,
            initialBaselineBpm = 74,
            levels = listOf(
                StimulusLevel(
                    levelNumber = 1,
                    title = "Küçük Stilize Çizim",
                    description = "Gözleri ve gövdesi yumuşatılmış, sevimli minimalist çizgi örümcek simgesi.",
                    visualKind = StimulusVisualKind.MINIMAL_DRAWING,
                    recommendedDurationSeconds = 15,
                    interactiveInstruction = "Çizime birkaç saniye sakince bak. Nefesini kontrol et."
                ),
                StimulusLevel(
                    levelNumber = 2,
                    title = "Sabit Vektörel Simge",
                    description = "Daha belirgin 8 bacaklı simetrik vektörel örümcek şekli.",
                    visualKind = StimulusVisualKind.STATIC_VECTOR,
                    recommendedDurationSeconds = 20,
                    interactiveInstruction = "Görselin sabit kaldığını fark et. Kalp atışının dengelenmesini bekle."
                ),
                StimulusLevel(
                    levelNumber = 3,
                    title = "Hafif Hareketli Simge",
                    description = "Yavaşça nefes alıp verir gibi hafifçe salınan animasyonlu örümcek.",
                    visualKind = StimulusVisualKind.GENTLE_ANIMATION,
                    recommendedDurationSeconds = 30,
                    interactiveInstruction = "Hareketin öngörülebilir olduğunu izle. Bedenindeki gevşemeyi hisset."
                ),
                StimulusLevel(
                    levelNumber = 4,
                    title = "İnteraktif Dokunma ve Yaklaşma",
                    description = "Kullanıcının parmağıyla boyutunu ve mesafesini kontrollü yönetebildiği interaktif örümcek.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 45,
                    interactiveInstruction = "Kaydırıcı ile örümceği kendine yaklaştır veya uzaklaştır. Kontrol tamamen sende."
                ),
                StimulusLevel(
                    levelNumber = 5,
                    title = "Bütünleşik Son Görev",
                    description = "Serbest gezinme senaryosu ve detaylı çevre etkileşimi.",
                    visualKind = StimulusVisualKind.ADVANCED_SCENARIO,
                    recommendedDurationSeconds = 60,
                    interactiveInstruction = "Ekranda beliren örümceğin yanındaki güvenli yaprak butonuna dokun."
                )
            )
        )
    }

    private fun createSnakePhobia(): Phobia {
        return Phobia(
            type = PhobiaType.SNAKE,
            isSelected = false,
            currentLevel = 1,
            progressPercent = 0,
            completedTasksCount = 0,
            levels = listOf(
                StimulusLevel(
                    levelNumber = 1,
                    title = "Basit Eğri Çizimi",
                    description = "Yılan formunu simgeleyen yumuşak, geometrik S eğrisi.",
                    visualKind = StimulusVisualKind.MINIMAL_DRAWING,
                    recommendedDurationSeconds = 15,
                    interactiveInstruction = "Yumuşak çizgileri incele. Bedeninde gerginlik olursa derin nefes al."
                ),
                StimulusLevel(
                    levelNumber = 2,
                    title = "Uzakta Duran Vektör",
                    description = "Ekranın uzak köşesinde sabit bekleyen minik yılan silüeti.",
                    visualKind = StimulusVisualKind.STATIC_VECTOR,
                    recommendedDurationSeconds = 25,
                    interactiveInstruction = "Mesafenin güvenli olduğunu gör. Sakin kalmayı sürdür."
                ),
                StimulusLevel(
                    levelNumber = 3,
                    title = "Hafif Salınım Hareketi",
                    description = "Dalga boyunda hafifçe salınan yumuşak geçişli yılan deseni.",
                    visualKind = StimulusVisualKind.GENTLE_ANIMATION,
                    recommendedDurationSeconds = 35,
                    interactiveInstruction = "Yavaş hareket ritmine ayak uydur. Nabzının sakinliğini izle."
                ),
                StimulusLevel(
                    levelNumber = 4,
                    title = "Kontrollü Yol Takibi",
                    description = "Yılanın ekran üzerinde çizdiği güvenli yolu parmağınla yönlendir.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 45,
                    interactiveInstruction = "Yolu sen belirle. Yılan sadece senin çizdiğin güvenli patikada ilerler."
                ),
                StimulusLevel(
                    levelNumber = 5,
                    title = "Detaylı Görsel Entegrasyon",
                    description = "Göz ve pul desenlerinin kontrollü görünürlüğü ile son maruz kalma.",
                    visualKind = StimulusVisualKind.ADVANCED_SCENARIO,
                    recommendedDurationSeconds = 60,
                    interactiveInstruction = "Sahneyi tamamlamak için ekrandaki dinlenme alanına dokun."
                )
            )
        )
    }

    private fun createDarknessPhobia(): Phobia {
        return Phobia(
            type = PhobiaType.DARKNESS,
            isSelected = true,
            currentLevel = 2,
            progressPercent = 40,
            completedTasksCount = 2,
            initialAssessmentFearScore = 7,
            initialBaselineBpm = 72,
            levels = listOf(
                StimulusLevel(
                    levelNumber = 1,
                    title = "Loş Gün Batımı Ortamı",
                    description = "Mavi ve mor tonlarında sakinleştirici loş bir gece gökyüzü sahnesi.",
                    visualKind = StimulusVisualKind.MINIMAL_DRAWING,
                    recommendedDurationSeconds = 20,
                    interactiveInstruction = "Loş ışıkta gözlerinin rahatladığını hisset. Sakin nefes al."
                ),
                StimulusLevel(
                    levelNumber = 2,
                    title = "Işık Açma-Kapama Butonu",
                    description = "Odanın ışığını kendi isteğinle loşlaştırıp aydınlatabildiğin interaktif lamba.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 30,
                    interactiveInstruction = "Işık anahtarına basarak ortamı 5 saniye karart, hazır olduğunda tekrar aç."
                ),
                StimulusLevel(
                    levelNumber = 3,
                    title = "Kademeli Kararan Sanal Oda",
                    description = "Ekran ışığı aniden değil, %100'den %30'a yavaşça 30 saniye boyunca düşer.",
                    visualKind = StimulusVisualKind.GENTLE_ANIMATION,
                    recommendedDurationSeconds = 40,
                    interactiveInstruction = "Karanlık artarken ortamın güvenli olduğunu kendine hatırlat."
                ),
                StimulusLevel(
                    levelNumber = 4,
                    title = "Fener ile Güvenli Arama",
                    description = "Karanlık oda içerisinde parmağını gezdirerek fener ışığıyla nesneleri keşfet.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 50,
                    interactiveInstruction = "Feneri hareket ettirip kapının ve pencerenin yerini gör."
                ),
                StimulusLevel(
                    levelNumber = 5,
                    title = "Kapıya Doğru İlerleme",
                    description = "Loş bir koridordan aydınlık kapıya doğru sakin adımlarla ilerleme görevi.",
                    visualKind = StimulusVisualKind.ADVANCED_SCENARIO,
                    recommendedDurationSeconds = 60,
                    interactiveInstruction = "Yeşil ışıklı çıkış kapısına ulaşana kadar sakin tempoda ilerle."
                )
            )
        )
    }

    private fun createHeightsPhobia(): Phobia {
        return Phobia(
            type = PhobiaType.HEIGHTS,
            isSelected = false,
            currentLevel = 1,
            progressPercent = 0,
            completedTasksCount = 0,
            levels = listOf(
                StimulusLevel(
                    levelNumber = 1,
                    title = "Yüksek Yapının Uzaktan Görünümü",
                    description = "Göz hizasından uzaktaki bir kule ve gökyüzü silüeti.",
                    visualKind = StimulusVisualKind.MINIMAL_DRAWING,
                    recommendedDurationSeconds = 20,
                    interactiveInstruction = "Ufuk çizgisine odaklan. Yerin sağlam olduğunu hatırla."
                ),
                StimulusLevel(
                    levelNumber = 2,
                    title = "Korumalı Balkon Manzarası",
                    description = "Sağlam korkulukları olan bir terastan uzaktaki ağaçları izleme.",
                    visualKind = StimulusVisualKind.STATIC_VECTOR,
                    recommendedDurationSeconds = 30,
                    interactiveInstruction = "Korkulukların varlığına odaklan. Destek aldığını hisset."
                ),
                StimulusLevel(
                    levelNumber = 3,
                    title = "Görüş Açısını Kontrollü Değiştirme",
                    description = "Kamerayı aşağı ve yukarı yavaşça kaydırarak yüksekliği kademeli yönetme.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 40,
                    interactiveInstruction = "Kaydırıcıyı aşağı doğru çekerek derinlik hissini kendi temponda test et."
                ),
                StimulusLevel(
                    levelNumber = 4,
                    title = "Köprüden Karşıya Geçiş",
                    description = "Geniş ve güvenli bir asma köprüde sanal adımlarla ilerleme.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 50,
                    interactiveInstruction = "Her adımda nabzını kontrol et. Rahatsız hissettiğinde dur."
                ),
                StimulusLevel(
                    levelNumber = 5,
                    title = "Zirvede Sakinlik Egzersizi",
                    description = "Yüksek noktada 60 saniye boyunca 4-7-8 nefes döngüsüyle kalabilme.",
                    visualKind = StimulusVisualKind.ADVANCED_SCENARIO,
                    recommendedDurationSeconds = 60,
                    interactiveInstruction = "Nefes dairesine odaklanarak oturumu tamamla."
                )
            )
        )
    }

    private fun createClaustrophobia(): Phobia {
        return Phobia(
            type = PhobiaType.CLAUSTROPHOBIA,
            isSelected = false,
            currentLevel = 1,
            progressPercent = 0,
            completedTasksCount = 0,
            levels = listOf(
                StimulusLevel(
                    levelNumber = 1,
                    title = "Geniş Açık Kapılı Oda",
                    description = "Geniş pencereleri ve açık büyük kapısı olan ferah sanal mekan.",
                    visualKind = StimulusVisualKind.MINIMAL_DRAWING,
                    recommendedDurationSeconds = 20,
                    interactiveInstruction = "Çıkışın tamamen açık ve erişilebilir olduğunu gör."
                ),
                StimulusLevel(
                    levelNumber = 2,
                    title = "Oda Boyutunu Ayarlama",
                    description = "Duvarların mesafesini parmağınla genişletip daraltabildiğin interaktif kontrol.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 30,
                    interactiveInstruction = "Alanı biraz daralt, ardından rahatlamak için tekrar genişlet."
                ),
                StimulusLevel(
                    levelNumber = 3,
                    title = "Pencere Açma Görevi",
                    description = "Daralan alanda pencere mandalını açarak içeri temiz hava ve ışık alma.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 40,
                    interactiveInstruction = "Pencereyi yukarı kaydırarak aç ve ferahlığı hisset."
                ),
                StimulusLevel(
                    levelNumber = 4,
                    title = "Sanal Asansör Kat Geçişi",
                    description = "Cam cepheli asansörde 1 kat yukarı çıkış simülasyonu.",
                    visualKind = StimulusVisualKind.GENTLE_ANIMATION,
                    recommendedDurationSeconds = 50,
                    interactiveInstruction = "Kabin hareket ederken nefesini ritmik tut."
                ),
                StimulusLevel(
                    levelNumber = 5,
                    title = "Kapalı Alanda Sakin Kalma",
                    description = "Sabit bir kabin içinde 60 saniye boyunca sakin nabız koruma.",
                    visualKind = StimulusVisualKind.ADVANCED_SCENARIO,
                    recommendedDurationSeconds = 60,
                    interactiveInstruction = "Zamanlayıcıyı takip et. Her an kapıyı açma butonuna basabilirsin."
                )
            )
        )
    }

    private fun createNeedlePhobia(): Phobia {
        return Phobia(
            type = PhobiaType.NEEDLE,
            isSelected = false,
            currentLevel = 1,
            progressPercent = 0,
            completedTasksCount = 0,
            levels = listOf(
                StimulusLevel(
                    levelNumber = 1,
                    title = "Basit Tıbbi Sembol",
                    description = "Mavi renkli, keskin olmayan stilize sağlık ikonu.",
                    visualKind = StimulusVisualKind.MINIMAL_DRAWING,
                    recommendedDurationSeconds = 15,
                    interactiveInstruction = "Sembolün yalnızca sağlık yardımını temsil ettiğini düşün."
                ),
                StimulusLevel(
                    levelNumber = 2,
                    title = "Şeffaf Enjektör Çizimi",
                    description = "İğne ucu olmayan, yalnızca sıvı haznesi görünen teknik çizim.",
                    visualKind = StimulusVisualKind.STATIC_VECTOR,
                    recommendedDurationSeconds = 25,
                    interactiveInstruction = "Çizimdeki ölçüm çizgilerini say. Dikkatin analitik olsun."
                ),
                StimulusLevel(
                    levelNumber = 3,
                    title = "Kademeli Detay Onayı",
                    description = "Kullanıcı hazır olduğunu onayladığında beliren ince çizgi iğne ucu.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 35,
                    interactiveInstruction = "Kendini hazır hissediyorsan 'Ayrıntıyı Göster' butonuna bas."
                ),
                StimulusLevel(
                    levelNumber = 4,
                    title = "Masa Üzerinde Hazırlık Sahnesi",
                    description = "Pamuk, antiseptik ve kapaklı enjektörün durduğu masa görünümü.",
                    visualKind = StimulusVisualKind.STATIC_VECTOR,
                    recommendedDurationSeconds = 45,
                    interactiveInstruction = "Tüm sürecin kontrollü ve hijyenik olduğunu fark et."
                ),
                StimulusLevel(
                    levelNumber = 5,
                    title = "Vazovagal Dengeleme Egzersizi",
                    description = "Tansiyon düşmesini engellemek için bacak ve kol kaslarını sıkma rehberi eşliğinde maruz kalma.",
                    visualKind = StimulusVisualKind.ADVANCED_SCENARIO,
                    recommendedDurationSeconds = 60,
                    interactiveInstruction = "Ekrandaki ger-bırak talimatıyla kaslarını sıkarak nabzını güçlü tut."
                )
            )
        )
    }

    private fun createBloodPhobia(): Phobia {
        return Phobia(
            type = PhobiaType.BLOOD,
            isSelected = false,
            currentLevel = 1,
            progressPercent = 0,
            completedTasksCount = 0,
            levels = listOf(
                StimulusLevel(
                    levelNumber = 1,
                    title = "Tek Damla Su/Renk Çizimi",
                    description = "Mavi veya turuncu renkli stilize su damlacığı.",
                    visualKind = StimulusVisualKind.MINIMAL_DRAWING,
                    recommendedDurationSeconds = 15,
                    interactiveInstruction = "Damlanın formuna bak. Tehlikesiz bir sıvı olduğunu fark et."
                ),
                StimulusLevel(
                    levelNumber = 2,
                    title = "Kırmızı Renk Tonu Alışması",
                    description = "Kırmızı tonlarının yumuşak bir degrade daire içinde gösterimi.",
                    visualKind = StimulusVisualKind.STATIC_VECTOR,
                    recommendedDurationSeconds = 25,
                    interactiveInstruction = "Kırmızı rengin doğal bir renk olduğunu kendine hatırlat."
                ),
                StimulusLevel(
                    levelNumber = 3,
                    title = "Yara Bandı ve Küçük Çizik İllüstrasyonu",
                    description = "Sevimli çizgi film tarzında yara bandı ve minik nokta.",
                    visualKind = StimulusVisualKind.STATIC_VECTOR,
                    recommendedDurationSeconds = 35,
                    interactiveInstruction = "İyileşme sürecini sembolize eden yara bandına odaklan."
                ),
                StimulusLevel(
                    levelNumber = 4,
                    title = "Tıbbi Kan Tüpü Görseli (Kullanıcı Onaylı)",
                    description = "Laboratuvar ortamında kapaklı bir test tüpü.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 45,
                    interactiveInstruction = "Görseli açmak için onayla. İstediğin an gizleyebilirsin."
                ),
                StimulusLevel(
                    levelNumber = 5,
                    title = "Bütünleşik Sakin Kalma Egzersizi",
                    description = "Vazovagal tepkiyi önleyici uygulamalı kas sıkma protokolü.",
                    visualKind = StimulusVisualKind.ADVANCED_SCENARIO,
                    recommendedDurationSeconds = 60,
                    interactiveInstruction = "Bedenini sıkı tutarak nabzını ve tansiyonunu dengede koru."
                )
            )
        )
    }

    private fun createFlightPhobia(): Phobia {
        return Phobia(
            type = PhobiaType.FLIGHT,
            isSelected = false,
            currentLevel = 1,
            progressPercent = 0,
            completedTasksCount = 0,
            levels = listOf(
                StimulusLevel(
                    levelNumber = 1,
                    title = "Kağıt Uçak ve Bulutlar",
                    description = "Gök mavisi arka planda huzurla süzülen kağıt uçak animasyonu.",
                    visualKind = StimulusVisualKind.MINIMAL_DRAWING,
                    recommendedDurationSeconds = 20,
                    interactiveInstruction = "Uçağın rüzgarla uyumunu izle. Gökyüzünün huzurunu hisset."
                ),
                StimulusLevel(
                    levelNumber = 2,
                    title = "Havalimanı Terminali ve Pencere",
                    description = "Uzakta pistte bekleyen uçağın pencere ardından görünümü.",
                    visualKind = StimulusVisualKind.STATIC_VECTOR,
                    recommendedDurationSeconds = 30,
                    interactiveInstruction = "Yolcuların sakin adımlarını ve güvenlik önlemlerini düşün."
                ),
                StimulusLevel(
                    levelNumber = 3,
                    title = "Uçak İçi Koltuk ve Pencere Sahnesi",
                    description = "Koltuktan bulutların izlendiği huzurlu uçuş anı.",
                    visualKind = StimulusVisualKind.GENTLE_ANIMATION,
                    recommendedDurationSeconds = 40,
                    interactiveInstruction = "Motorun sakin uğultusunu ve uçağın aerodinamik dengesini hayal et."
                ),
                StimulusLevel(
                    levelNumber = 4,
                    title = "Hafif Türbülans ve İrtifa Simülasyonu",
                    description = "Küçük sarsıntı görseliyle birlikte pilot anonsu rahatlatması.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 50,
                    interactiveInstruction = "Türbülansın yoldaki kasisler gibi olağan olduğunu hatırla."
                ),
                StimulusLevel(
                    levelNumber = 5,
                    title = "Başarılı İniş ve Tamamlama",
                    description = "Piste güvenle teker koyma ve terminale yanaşma aşaması.",
                    visualKind = StimulusVisualKind.ADVANCED_SCENARIO,
                    recommendedDurationSeconds = 60,
                    interactiveInstruction = "Güvenli inişi kutla ve oturumu tamamla."
                )
            )
        )
    }

    private fun createDogPhobia(): Phobia {
        return Phobia(
            type = PhobiaType.DOG,
            isSelected = false,
            currentLevel = 1,
            progressPercent = 0,
            completedTasksCount = 0,
            levels = listOf(
                StimulusLevel(
                    levelNumber = 1,
                    title = "Sevimli Çizgi Köpek Pati İzi",
                    description = "Mavi ve beyaz tonlarında zararsız pati çizimleri.",
                    visualKind = StimulusVisualKind.MINIMAL_DRAWING,
                    recommendedDurationSeconds = 15,
                    interactiveInstruction = "Pati izlerinin dostça bir selam olduğunu düşün."
                ),
                StimulusLevel(
                    levelNumber = 2,
                    title = "Uyuyan Köpek Silüeti",
                    description = "Uzakta kıvrılmış uyuyan sakin bir köpek çizimi.",
                    visualKind = StimulusVisualKind.STATIC_VECTOR,
                    recommendedDurationSeconds = 25,
                    interactiveInstruction = "Köpeğin dinlenişindeki huzura ve hareketsizliğe odaklan."
                ),
                StimulusLevel(
                    levelNumber = 3,
                    title = "Kuyruk Sallayan Dost Karakter",
                    description = "Yavaşça kuyruk sallayan dost canlısı küçük köpek animasyonu.",
                    visualKind = StimulusVisualKind.GENTLE_ANIMATION,
                    recommendedDurationSeconds = 35,
                    interactiveInstruction = "Kuyruk sallamanın bir iletişim ve dostluk işareti olduğunu hatırla."
                ),
                StimulusLevel(
                    levelNumber = 4,
                    title = "Tasmayla Yürüyen Köpek",
                    description = "Sahibinin yanında kontrollü ve sakin yürüyen köpek senaryosu.",
                    visualKind = StimulusVisualKind.INTERACTIVE_TASK,
                    recommendedDurationSeconds = 45,
                    interactiveInstruction = "Köpeğin sahibinin kontrolünde ve kurallara bağlı olduğunu izle."
                ),
                StimulusLevel(
                    levelNumber = 5,
                    title = "Sanal Sevme ve Yakınlaşma",
                    description = "Ekranda beliren köpeğin başını parmağınla okşayarak görevi tamamlama.",
                    visualKind = StimulusVisualKind.ADVANCED_SCENARIO,
                    recommendedDurationSeconds = 60,
                    interactiveInstruction = "Parmağını ekranda gezdirerek sakinliği onayla."
                )
            )
        )
    }
}
