package com.fearless.app.data.model

enum class PhobiaType(
    val id: String,
    val trName: String,
    val enName: String,
    val scientificName: String,
    val shortDescription: String
) {
    SPIDER(
        id = "spider",
        trName = "Örümcek",
        enName = "Spider",
        scientificName = "Arachnophobia",
        shortDescription = "Örümcek ve eklembacaklılara karşı yoğun korku"
    ),
    SNAKE(
        id = "snake",
        trName = "Yılan",
        enName = "Snake",
        scientificName = "Ophidiophobia",
        shortDescription = "Sürüngenler ve yılanlara karşı kontrolsüz tedirginlik"
    ),
    DARKNESS(
        id = "darkness",
        trName = "Karanlık",
        enName = "Darkness",
        scientificName = "Nyctophobia",
        shortDescription = "Görüşün kısıtlandığı loş ve ışıksız ortamlara karşı kaygı"
    ),
    HEIGHTS(
        id = "heights",
        trName = "Yükseklik",
        enName = "Heights",
        scientificName = "Acrophobia",
        shortDescription = "Balkon, köprü veya yüksek yapılarda denge ve mesafe tedirginliği"
    ),
    CLAUSTROPHOBIA(
        id = "claustrophobia",
        trName = "Kapalı Alan",
        enName = "Claustrophobia",
        scientificName = "Claustrophobia",
        shortDescription = "Asansör, dar oda ve kilitli alanlarda sıkışma hissi"
    ),
    NEEDLE(
        id = "needle",
        trName = "İğne",
        enName = "Needle",
        scientificName = "Trypanophobia",
        shortDescription = "Enjeksiyon ve tıbbi iğnelere karşı otonom bayılma/kaygı tepkisi"
    ),
    BLOOD(
        id = "blood",
        trName = "Kan",
        enName = "Blood",
        scientificName = "Hemophobia",
        shortDescription = "Kan görmeye karşı vazovagal ve psikolojik hassasiyet"
    ),
    FLIGHT(
        id = "flight",
        trName = "Uçak",
        enName = "Flight",
        scientificName = "Aerophobia",
        shortDescription = "Hava yolu seyahati ve türbülans senaryolarına karşı korku"
    ),
    DOG(
        id = "dog",
        trName = "Köpek",
        enName = "Dog",
        scientificName = "Cynophobia",
        shortDescription = "Köpeklerin ani hareketlerine veya havlamalarına karşı kaygı"
    );

    fun displayName(isEn: Boolean): String = if (isEn) enName else trName
}
