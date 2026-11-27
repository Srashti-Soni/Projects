import { Client } from '@stomp/stompjs';

let stompClient = null;

export const connectWebSocket = (onFraudAlert, onTransactionUpdate) => {
    stompClient = new Client({
        brokerURL: 'ws://localhost:8081/ws/websocket',
        reconnectDelay: 5000,

        onConnect: () => {
            console.log('WebSocket Connected!');

            stompClient.subscribe('/topic/fraud-alerts', (message) => {
                const data = JSON.parse(message.body);
                onFraudAlert(data);
            });

            stompClient.subscribe('/topic/transactions', (message) => {
                const data = JSON.parse(message.body);
                onTransactionUpdate(data);
            });
        },

        onDisconnect: () => {
            console.log('WebSocket Disconnected');
        },

        onStompError: (frame) => {
            console.error('STOMP Error:', frame);
        }
    });

    stompClient.activate();
};

export const disconnectWebSocket = () => {
    if (stompClient) {
        stompClient.deactivate();
    }
};