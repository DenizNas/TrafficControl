# Bu harita, hangi amirin hangi ekip kodu aralıklarından sorumlu olduğunu tanımlar.
AMIR_EKIP_KODU_MAP = {
    # A Bölgesi Amiri
    "5516": [
        (5530, 55140), (55210, 55299), (55350, 55399), (55401, 55499)
    ],
    # B Bölgesi Amiri
    "5616": [
        (5630, 56140), (56210, 56299), (56350, 56399), (56401, 56499)
    ],
    # C Bölgesi Amiri
    "5716": [
        (5730, 57140), (57210, 57299), (57350, 57399), (57401, 57499)
    ],
    # Çevre Yolları Amiri
    "56516": [
        (56530, 56599), (56620, 56699), (56701, 56709)
    ],
    # Siviller Amiri
    "54516": [
        (54522, 54599), (54620, 54699)
    ]
}

def get_allowed_ekip_kodu_ranges(amir_sicil: str) -> list[tuple[int, int]]:
    """
    Bir Ekip Amiri'nin sicil numarasını alır ve sorumlu olduğu
    ekip kodu aralıklarının listesini döndürür.
    Eğer amir haritada yoksa, boş bir liste döner.
    """
    return AMIR_EKIP_KODU_MAP.get(amir_sicil, [])