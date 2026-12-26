VARIABILES>
esto i : numerus 0;
esto suma : numerus 0;

MAIOR>
dum (i < 5) {
    si (i == 2) {
        i = i + 1;
        perge;
    }
    suma = suma + i;
    i = i + 1;
}
>> suma;

facere {
    suma = suma + 1;
} dum (suma < 8);
>> suma;

per (esto j : numerus 0; j < 3; j = j + 1) {
    si (j == 1) {
        perge;
    }
    >> j;
}

esto k : numerus 0;
dum (verum) {
    k = k + 1;
    si (k == 2) {
        interrumpe;
    }
}
>> k;
FINIS;
