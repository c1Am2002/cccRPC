package protocol;

import lombok.Getter;

/**
 * 协议消息的状态枚举
 *
 */
@Getter
public enum protocolMessageStatusEnum {
    OK("ok", 20),
    BAD_REQUEST("badRequest", 40),
    BAD_RESPONSE("badResponse", 50);
    private final String text;

    private final int value;

    protocolMessageStatusEnum(String text, int value) {
        this.text = text;
        this.value = value;
    }
    /**
     * 根据 value 获取枚举
     *
     * @param value
     * @return
     */
    public static protocolMessageStatusEnum getEnumByValue(int value) {
        for (protocolMessageStatusEnum anEnum : protocolMessageStatusEnum.values()) {
            if (anEnum.value == value) {
                return anEnum;
            }
        }
        return null;
    }
}
