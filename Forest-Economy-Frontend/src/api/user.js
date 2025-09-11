import request from "@/utils/request";

export const deleteUserByIdApi = (id) => request.delete(`/home?id=${id}`);
