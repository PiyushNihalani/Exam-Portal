import api from "./axiosInstance"
export const getAvailableTests = (p=0,s=20) => api.get(`/student/tests?page=${p}&size=${s}`)
export const startTest         = testUuid => api.post(`/student/tests/${testUuid}/start`)
export const ping              = (stUuid, secs) => api.patch(`/student/tests/${stUuid}/ping`, { remainingTimeSeconds: secs })
export const submitTest        = (stUuid,data) => api.post(`/student/tests/${stUuid}/submit`, data)
export const getResult         = stUuid => api.get(`/student/tests/${stUuid}/result`)
