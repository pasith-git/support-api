package com.bp.api.helpers;

import java.util.HashMap;

import org.springframework.stereotype.Component;

@Component
public class LaoCoverteringHelper {

    HashMap<String, String> mapLao2OT;
    HashMap<String, String> mapOT2Lao;

    public LaoCoverteringHelper() {
        mapLao2OT = new HashMap<String, String>();
        mapLao2OT.put("¡", "ກ");
        mapLao2OT.put("¢", "ຂ");
        mapLao2OT.put("£", "ຄ");
        mapLao2OT.put("¤", "ງ");
        mapLao2OT.put("¥", "ຈ");
        mapLao2OT.put("§", "ຊ");
        mapLao2OT.put("¨", "ຍ");
        mapLao2OT.put("©", "ດ");
        mapLao2OT.put("ª", "ຕ");
        mapLao2OT.put("«", "ຖ");
        mapLao2OT.put("ê", "ທ");
        mapLao2OT.put("­", "ນ");
        mapLao2OT.put("ß", "ນ");
        mapLao2OT.put("®", "ບ");
        mapLao2OT.put("¯", "ປ");
        mapLao2OT.put("°", "ຜ");
        mapLao2OT.put("±", "ຝ");
        mapLao2OT.put("²", "ພ");
        mapLao2OT.put("³", "ຟ");
        mapLao2OT.put("´", "ມ");
        mapLao2OT.put("µ", "ຢ");
        mapLao2OT.put("ë", "ຣ");
        mapLao2OT.put("ì", "ລ");
        mapLao2OT.put("¸", "ວ");
        mapLao2OT.put("¦", "ສ");
        mapLao2OT.put("¹", "ຫ");
        mapLao2OT.put("º", "ອ");
        mapLao2OT.put("»", "ຮ");
        mapLao2OT.put("Æ", "ຯ");
        mapLao2OT.put("½", "ະ");
        mapLao2OT.put("ñ", "ັ");
        mapLao2OT.put("¾", "າ");
        mapLao2OT.put("¿", "ຳ");
        mapLao2OT.put("ò", "ິ");
        mapLao2OT.put("ó", "ີ");
        mapLao2OT.put("ô", "ຶ");
        mapLao2OT.put("õ", "ື");
        mapLao2OT.put("Ý", "ຸ");
        mapLao2OT.put("Þ", "ູ");
        mapLao2OT.put("ö", "ົ");
        mapLao2OT.put("ù", "ຼ");
        mapLao2OT.put("¼", "ຽ");
        mapLao2OT.put("À", "ເ");
        mapLao2OT.put("Á", "ແ");
        mapLao2OT.put("Â", "ໂ");
        mapLao2OT.put("Ã", "ໃ");
        mapLao2OT.put("Ä", "ໄ");
        mapLao2OT.put("Å", "ໆ");
        mapLao2OT.put("È", "່");
        mapLao2OT.put("É", "້");
        mapLao2OT.put("Ê", "໊");
        mapLao2OT.put("Ë", "໋");
        mapLao2OT.put("Ì", "໌");
        mapLao2OT.put("ð", "ໍ");
        mapLao2OT.put("à", "໐");
        mapLao2OT.put("á", "໑");
        mapLao2OT.put("â", "໒");
        mapLao2OT.put("ã", "໓");
        mapLao2OT.put("ä", "໔");
        mapLao2OT.put("å", "໕");
        mapLao2OT.put("æ", "໖");
        mapLao2OT.put("ç", "໗");
        mapLao2OT.put("è", "໘");
        mapLao2OT.put("é", "໙");
        mapLao2OT.put("Î", "ໜ");
        mapLao2OT.put("Ï", "ໝ");
        mapLao2OT.put("Ç", "₭");
        mapLao2OT.put("ú", "່");
        mapLao2OT.put("û", "້");
        mapLao2OT.put("ü", "໊");
        mapLao2OT.put("÷", "ຸ");
        mapLao2OT.put("ø", "ູ");
        mapLao2OT.put("Ò", "ໍ່");
        mapLao2OT.put("„", "ັ່");
        mapLao2OT.put("…", "ິ່");
        mapLao2OT.put("†", "ີ່");
        mapLao2OT.put("‡", "ຶ່");
        mapLao2OT.put("ˆ", "ື່");
        mapLao2OT.put("‰", "ົ່");
        mapLao2OT.put("Ó", "ໍ່");
        mapLao2OT.put("˜", "ັ້");
        mapLao2OT.put("™", "ິ້");
        mapLao2OT.put("š", "ີ້");
        mapLao2OT.put("›", "ຶ້");
        mapLao2OT.put("œ", "ື້");
        mapLao2OT.put("í", "ົ້");
        mapLao2OT.put("Í", "ຫຼ");
        mapLao2OT.put("Ð", "ຸ");
        mapLao2OT.put("Ñ", "ູ");
        mapLao2OT.put("Ô", "ໍ່າ");
        mapLao2OT.put("Õ", "ໍ້າ");
        mapLao2OT.put("-", "");
        mapLao2OT.put("Œ", "-");

        // TO2Lao
        mapOT2Lao = new HashMap<String, String>();
        mapOT2Lao.put("ກ", "¡");
        mapOT2Lao.put("ຂ", "¢");
        mapOT2Lao.put("ຄ", "£");
        mapOT2Lao.put("ງ", "¤");
        mapOT2Lao.put("ຈ", "¥");
        mapOT2Lao.put("ຊ", "§");
        mapOT2Lao.put("ຍ", "¨");
        mapOT2Lao.put("ດ", "©");
        mapOT2Lao.put("ຕ", "ª");
        mapOT2Lao.put("ຖ", "«");
        mapOT2Lao.put("ທ", "ê");
        mapOT2Lao.put("ນ", "­");
        mapOT2Lao.put("ນ", "ß");
        mapOT2Lao.put("ບ", "®");
        mapOT2Lao.put("ປ", "¯");
        mapOT2Lao.put("ຜ", "°");
        mapOT2Lao.put("ຝ", "±");
        mapOT2Lao.put("ພ", "²");
        mapOT2Lao.put("ຟ", "³");
        mapOT2Lao.put("ມ", "´");
        mapOT2Lao.put("ຢ", "µ");
        mapOT2Lao.put("ຣ", "ë");
        mapOT2Lao.put("ລ", "ì");
        mapOT2Lao.put("ວ", "¸");
        mapOT2Lao.put("ສ", "¦");
        mapOT2Lao.put("ຫ", "¹");
        mapOT2Lao.put("ອ", "º");
        mapOT2Lao.put("ຮ", "»");
        mapOT2Lao.put("ຯ", "Æ");
        mapOT2Lao.put("ະ", "½");
        mapOT2Lao.put("ັ", "ñ");
        mapOT2Lao.put("າ", "¾");
        mapOT2Lao.put("ຳ", "¿");
        mapOT2Lao.put("ິ", "ò");
        mapOT2Lao.put("ີ", "ó");
        mapOT2Lao.put("ຶ", "ô");
        mapOT2Lao.put("ື", "õ");
        mapOT2Lao.put("ຸ", "Ý");
        mapOT2Lao.put("ູ", "Þ");
        mapOT2Lao.put("ົ", "ö");
        mapOT2Lao.put("ຼ", "ù");
        mapOT2Lao.put("ຽ", "¼");
        mapOT2Lao.put("ເ", "À");
        mapOT2Lao.put("ແ", "Á");
        mapOT2Lao.put("ໂ", "Â");
        mapOT2Lao.put("ໃ", "Ã");
        mapOT2Lao.put("ໄ", "Ä");
        mapOT2Lao.put("ໆ", "Å");
        mapOT2Lao.put("່", "È");
        mapOT2Lao.put("້", "É");
        mapOT2Lao.put("໊", "Ê");
        mapOT2Lao.put("໋", "Ë");
        mapOT2Lao.put("໌", "Ì");
        mapOT2Lao.put("ໍ", "ð");
        mapOT2Lao.put("໐", "à");
        mapOT2Lao.put("໑", "á");
        mapOT2Lao.put("໒", "â");
        mapOT2Lao.put("໓", "ã");
        mapOT2Lao.put("໔", "ä");
        mapOT2Lao.put("໕", ",å");
        mapOT2Lao.put("໖", "æ");
        mapOT2Lao.put("໗", "ç");
        mapOT2Lao.put("໘", "è");
        mapOT2Lao.put("໙", "é");
        mapOT2Lao.put("ໜ", "Î");
        mapOT2Lao.put("ໝ", "Ï");
        mapOT2Lao.put("₭", "Ç");
        mapOT2Lao.put("່", "ú");
        mapOT2Lao.put("້", "û");
        mapOT2Lao.put("໊", "ü");
        mapOT2Lao.put("ຸ", "÷");
        mapOT2Lao.put("ູ", "ø");
        mapOT2Lao.put("ໍ່", "Ò");
        mapOT2Lao.put("ັ່", "„");
        mapOT2Lao.put("ິ່", "…");
        mapOT2Lao.put("ີ່", "†");
        mapOT2Lao.put("ຶ່", "‡");
        mapOT2Lao.put("ື່", "ˆ");
        mapOT2Lao.put("ົ່", "‰");
        mapOT2Lao.put("ໍ່", "Ó");
        mapOT2Lao.put("ັ້", "˜");
        mapOT2Lao.put("ິ້", "™");
        mapOT2Lao.put("ີ້", "š");
        mapOT2Lao.put("ຶ້", "›");
        mapOT2Lao.put("ື້", "œ");
        mapOT2Lao.put("ົ້", "í");
        mapOT2Lao.put("ຫຼ", "Í");
        mapOT2Lao.put("ຸ", "Ð");
        mapOT2Lao.put("ູ", "Ñ");
        mapOT2Lao.put("ໍ່າ", "Ô");
        mapOT2Lao.put("ໍ້າ", "Õ");
        mapOT2Lao.put("", "-");
        mapOT2Lao.put("-", "Œ");
    }

    public String otToLaos(String message) {
        String res = "";
        for (int i = 0; i < message.length(); i++) {
            String oldchar = Character.toString(message.charAt(i));
            if (mapLao2OT.containsKey(oldchar))
                res += mapLao2OT.get(oldchar);
            else
                res += oldchar;
        }
        return res;
    }

    public String laosToOt(String message) {
        String res = "";
        for (int i = 0; i < message.length(); i++) {
            String oldchar = Character.toString(message.charAt(i));
            if (mapOT2Lao.containsKey(oldchar))
                res += mapOT2Lao.get(oldchar);
            else
                res += oldchar;
        }
        return res;
    }
}
