import api from "./axiosInstance"
export const getCategories      = ({ p = 0, s = 50, activeOnly = false } = {}) => {
  const q = new URLSearchParams({ page: p, size: s, sort: "name" })
  if (activeOnly) q.set("activeOnly", "true")
  return api.get(`/admin/categories?${q}`)
}
export const createCategory     = data => api.post("/admin/categories", data)
export const updateCategory     = (uuid,data) => api.put(`/admin/categories/${uuid}`, data)
export const activateCategory   = uuid => api.patch(`/admin/categories/${uuid}/activate`)
export const deactivateCategory = uuid => api.patch(`/admin/categories/${uuid}/deactivate`)
export const deleteCategory     = uuid => api.delete(`/admin/categories/${uuid}`)
export const getQuestions       = (catUuid,p=0,s=20,{ activeOnly = false } = {}) => {
  const q = new URLSearchParams({ page: p, size: s })
  if (catUuid) q.set("categoryUuid", catUuid)
  if (activeOnly) q.set("activeOnly", "true")
  return api.get(`/admin/questions?${q}`)
}
export const createQuestion     = data => api.post("/admin/questions", data)
export const updateQuestion     = (uuid,data) => api.put(`/admin/questions/${uuid}`, data)
export const activateQuestion   = uuid => api.patch(`/admin/questions/${uuid}/activate`)
export const deactivateQuestion = uuid => api.patch(`/admin/questions/${uuid}/deactivate`)
export const deleteQuestion     = uuid => api.delete(`/admin/questions/${uuid}`)
export const getTests           = (p=0,s=20,{ activeOnly = false } = {}) => {
  const q = new URLSearchParams({ page: p, size: s })
  if (activeOnly) q.set("activeOnly", "true")
  return api.get(`/admin/tests?${q}`)
}
export const createTest         = data => api.post("/admin/tests", data)
export const updateTest         = (uuid,data) => api.put(`/admin/tests/${uuid}`, data)
export const deleteTest         = uuid => api.delete(`/admin/tests/${uuid}`)
export const activateTest       = uuid => api.patch(`/admin/tests/${uuid}/activate`)
export const deactivateTest     = uuid => api.patch(`/admin/tests/${uuid}/deactivate`)
export const getTestQuestions   = uuid => api.get(`/admin/tests/${uuid}/questions`)
export const addTestQuestion    = (uuid,data) => api.post(`/admin/tests/${uuid}/questions`, data)
export const removeTestQuestion = (tUuid,qUuid) => api.delete(`/admin/tests/${tUuid}/questions/${qUuid}`)
export const getDashboard       = () => api.get("/admin/dashboard")
export const getTestResults     = testUuid => api.get(`/admin/results/${testUuid}`)
export const createStudent      = data => api.post("/admin/students", data)
export const getStudents        = (p=0,s=20,{ activeOnly = false } = {}) => {
  const q = new URLSearchParams({ page: p, size: s, sort: "name" })
  if (activeOnly) q.set("activeOnly", "true")
  return api.get(`/admin/students?${q}`)
}
export const updateStudent      = (uuid,data) => api.put(`/admin/students/${uuid}`, data)
export const activateStudent    = uuid => api.patch(`/admin/students/${uuid}/activate`)
export const deactivateStudent  = uuid => api.patch(`/admin/students/${uuid}/deactivate`)
