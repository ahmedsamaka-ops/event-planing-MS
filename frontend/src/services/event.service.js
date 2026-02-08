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
      // Build query string from search params
      const params = new URLSearchParams({
        page: page.toString(),
        size: size.toString(),
        ...Object.fromEntries(
          Object.entries(searchParams).filter(([_, v]) => v !== '' && v !== null && v !== undefined)
        )
      });
      const response = await api.get(`/events/search?${params.toString()}`);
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
  },

  // Create event
  createEvent: async (eventData) => {
    try {
      const response = await api.post('/events', eventData);
      return response.data;
    } catch (error) {
      console.error('Error creating event:', error);
      throw error;
    }
  },

  // Update event
  updateEvent: async (id, eventData) => {
    try {
      const response = await api.put(`/events/${id}`, eventData);
      return response.data;
    } catch (error) {
      console.error(`Error updating event ${id}:`, error);
      throw error;
    }
  },

  // Delete event
  deleteEvent: async (id) => {
    try {
      const response = await api.delete(`/events/${id}`);
      return response.data;
    } catch (error) {
      console.error(`Error deleting event ${id}:`, error);
      throw error;
    }
  },

  // Get statistics
  getStatistics: async () => {
    try {
      const response = await api.get('/events/stats');
      return response.data;
    } catch (error) {
      console.error('Error getting statistics:', error);
      throw error;
    }
  },

  // Get event-specific statistics
  getEventStats: async (id) => {
    try {
      const response = await api.get(`/events/${id}/stats`);
      return response.data;
    } catch (error) {
      console.error(`Error getting stats for event ${id}:`, error);
      throw error;
    }
  }
};

export default EventService;
