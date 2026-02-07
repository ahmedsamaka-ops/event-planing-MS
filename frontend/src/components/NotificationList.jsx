import React, { useState, useEffect } from 'react';
import NotificationService from '../services/notification.service';

const NotificationList = () => {
    const [notifications, setNotifications] = useState([]);

    useEffect(() => {
        const fetchNotifs = async () => {
            const data = await NotificationService.getNotifications();
            setNotifications(data);
        };
        fetchNotifs();
    }, []);

    const handleMarkAsRead = async (id) => {
        await NotificationService.markAsRead(id);
        setNotifications(notifications.map(n =>
            n.id === id ? { ...n, read: true } : n
        ));
    };

    return (
        <div>
            <h2 className="text-xl font-semibold mb-6">Vos Notifications</h2>
            <div className="space-y-4">
                {notifications.map(n => (
                    <div
                        key={n.id}
                        className={`p-4 rounded-lg border ${n.read ? 'bg-white border-gray-200' : 'bg-blue-50 border-blue-200'}`}
                    >
                        <div className="flex justify-between">
                            <p className={`text-sm ${n.read ? 'text-gray-800' : 'text-blue-900 font-semibold'}`}>
                                {n.message}
                            </p>
                            <span className="text-xs text-gray-500">
                                {new Date(n.date).toLocaleDateString()}
                            </span>
                        </div>
                        {!n.read && (
                            <button
                                onClick={() => handleMarkAsRead(n.id)}
                                className="text-xs text-indigo-600 hover:text-indigo-800 mt-2"
                            >
                                Marquer comme lu
                            </button>
                        )}
                    </div>
                ))}
            </div>
        </div>
    );
};

export default NotificationList;
