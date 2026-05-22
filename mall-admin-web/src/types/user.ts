export interface UserVO {
  id: number;
  username: string;
  nickname?: string;
  phone?: string;
  email?: string;
  avatar?: string;
  status: number;
}

export interface MenuVO {
  id: number;
  parentId: number;
  name: string;
  path?: string;
  component?: string;
  permCode?: string;
  type: number;
  sort: number;
  children: MenuVO[];
}

export interface UserDetailVO {
  user: UserVO;
  roles: string[];
  perms: string[];
  menus: MenuVO[];
}

export interface LoginVO {
  token: string;
  userDetail: UserDetailVO;
}

export interface UserLoginDTO {
  username: string;
  password: string;
}

export interface UserQueryDTO {
  username?: string;
  phone?: string;
  status?: number;
  pageNum: number;
  pageSize: number;
}

export interface RoleVO {
  id: number;
  name: string;
  code: string;
  description?: string;
}

export interface RoleSaveDTO {
  id?: number;
  name: string;
  code: string;
  description?: string;
}

export interface RoleMenuAssignDTO {
  roleId: number;
  menuIds: number[];
}

export interface UserRoleAssignDTO {
  userId: number;
  roleIds: number[];
}

export interface MenuSaveDTO {
  id?: number;
  parentId: number;
  name: string;
  path?: string;
  component?: string;
  permCode?: string;
  type: number;
  sort?: number;
}

export interface PageVO<T> {
  records: T[];
  total: number;
  pageNum: number;
  pageSize: number;
  pages: number;
}
