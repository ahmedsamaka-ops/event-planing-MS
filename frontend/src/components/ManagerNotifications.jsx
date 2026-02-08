import React, { useState, useEffect } from 'react';
import NotificationService from '../services/notification.service';

const ManagerNotifications = () => {
    const [notifications, setNotifications] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchNotifications();
        // Poll for new notifications every 30 seconds
        const interval = setInterval(fetchNotifications, 30000);
        return () => clearInterval(interval);
    }, []);

    const fetchNotifications = async () => {
        try {
            const data = await NotificationService.getNotifications();
            setNotifications(data.content || data || []);
        } catch (error) {
            console.error("Failed to fetch notifications", error);
        } finally {
            setLoading(false);
        }
    };

    const markAsRead = async (id) => {
        try {
            await NotificationService.markAsRead(id);
            setNotifications(notifications.map(n =>
                n.id === id ? { ...n, lu: true } : n
            ));
        } catch (error) {
            console.error("Failed to mark as read", error);
        }
    };

    const getNotificationIcon = (type) => {
        switch (type) {
            case 'RESERVATION': return '📅';
            case 'OFFER_EXPIRED': return '⏰';
            case 'LOW_AVAILABILITY': return '⚠️';
            default: return '📢';
        }
    };

    if (loading) {
        return <div className="text-center py-8">Chargement des notifications...</div>;
    }

    return (
        <div className="space-y-3">
            <h3 className="text-lg font-bold mb-4">Notifications</h3>
            {notifications.length === 0 ? (
                <div className="text-center py-8 text-gray-500">Aucune notification</div>
            ) : (
                notifications.map((notif) => (
                    <div
                        key={notif.id}
                        className={`p-4 rounded-lg border ${notif.lu ? 'bg-white border-gray-200' : 'bg-blue-50 border-blue-200'
                            } hover:shadow transition-shadow cursor-pointer`}
                        onClick={() => !notif.lu && markAsRead(notif.id)}
                    >
                        <div className="flex items-start">
                            <span className="text-2xl mr-3">{getNotificationIcon(notif.type)}</span>
                            <div className="flex-grow">
                                <p className={`text-sm ${notif.lu ? 'text-gray-700' : 'font-semibold text-gray-900'}`}>
                                    {notif.message}
                                </p>
                                <p className="text-xs text-gray-500 mt-1">
                                    {new Date(notif.createdAt).toLocaleString('fr-FR')}
                                </p>
                            </div>
                            {!notif.lu && (
                                <span className="ml-2 w-2 h-2 bg-blue-600 rounded-full"></span>
                            )}
                        </div>
                    </div>
                ))
            )}
        </div>
    );
};

export default ManagerNotifications;
