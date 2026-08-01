/*
 * ESP32-C6 Matter Bridge Snippet
 * Requires esp-matter SDK
 */

#include <esp_matter.h>
#include <esp_log.h>
#include "lwip/sockets.h"

static const char *TAG = "MatterBridge";
static const uint8_t PC_MAC[] = {0xAA, 0xBB, 0xCC, 0xDD, 0xEE, 0xFF}; // PCのMACアドレス
static const char *PC_IP = "192.168.1.100";
static const int PC_SHUTDOWN_PORT = 8888;
static const char *SHUTDOWN_TOKEN = "MY_SECRET_SHUTDOWN_TOKEN_123";

// Wake-on-LANの送信
void send_wol() {
    uint8_t packet[102];
    memset(packet, 0xFF, 6);
    for (int i = 0; i < 16; i++) {
        memcpy(&packet[6 + i * 6], PC_MAC, 6);
    }

    int sock = socket(AF_INET, SOCK_DGRAM, IPPROTO_UDP);
    struct sockaddr_in dest;
    dest.sin_family = AF_INET;
    dest.sin_port = htons(9);
    dest.sin_addr.s_addr = inet_addr("255.255.255.255");

    int broadcast = 1;
    setsockopt(sock, SOL_SOCKET, SO_BROADCAST, &broadcast, sizeof(broadcast));
    sendto(sock, packet, sizeof(packet), 0, (struct sockaddr *)&dest, sizeof(dest));
    close(sock);
    ESP_LOGI(TAG, "WOL Magic Packet sent.");
}

// TCPシャットダウン命令の送信
void send_shutdown() {
    int sock = socket(AF_INET, SOCK_STREAM, IPPROTO_TCP);
    struct sockaddr_in dest;
    dest.sin_family = AF_INET;
    dest.sin_port = htons(PC_SHUTDOWN_PORT);
    dest.sin_addr.s_addr = inet_addr(PC_IP);

    if (connect(sock, (struct sockaddr *)&dest, sizeof(dest)) == 0) {
        send(sock, SHUTDOWN_TOKEN, strlen(SHUTDOWN_TOKEN), 0);
        ESP_LOGI(TAG, "Shutdown token sent via TCP.");
    }
    close(sock);
}

// Matterアトリビュート更新時のコールバック
static esp_err_t app_attribute_update_cb(callback_type_t type, uint16_t endpoint_id, uint32_t cluster_id,
                                         uint32_t attribute_id, esp_matter_attr_val_t *val, void *priv_data) {
    if (type == PRE_UPDATE && cluster_id == OnOff::Id && attribute_id == OnOff::Attributes::OnOff::Id) {
        if (val->val.b) {
            send_wol();
        } else {
            send_shutdown();
        }
    }
    return ESP_OK;
}
