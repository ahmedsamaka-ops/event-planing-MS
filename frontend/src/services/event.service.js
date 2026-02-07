import api from './api';

const EventService = {
  // Search events with filters
  getEvent: async (id) => {
    try {
      const response = await api.get(`/events/${id}`);
      return response.data;
    } catch (error) {
      console.error(`Error getting event ${id}:`, error);
      throw error;
    }
  },

  searchEvents: async (searchParams, page = 0, size = 10) => {
    try {
      const response = await api.post(`/events/search?page=${page}&size=${size}`, searchParams);
      return response.data;
    } catch (error) {
      console.error('Error searching events:', error);
      throw error;
    }
  },

  // Get event by ID
  getEventById: async (id) => {
    try {
      const response = await api.get(`/events/${id}`);
      return response.data;
    } catch (error) {
      console.error(`Error getting event ${id}:`, error);
      throw error;
    }
  },

  // Get all events
  getAllEvents: async (page = 0, size = 10) => {
    try {
      const response = await api.get(`/events?page=${page}&size=${size}`);
      return response.data;
    } catch (error) {
      console.error('Error getting all events:', error);
      throw error;
    }
  }
};

export default EventService;
