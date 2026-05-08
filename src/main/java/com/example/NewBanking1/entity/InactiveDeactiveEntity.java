package com.example.NewBanking1.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="actveInactive")
public class InactiveDeactiveEntity {
	@Id
	@Column
	private Long id;
	
	
	@Column
	private Long inactive;
	@Column
	private Long deactive;
	public Long getInactive() {
		return inactive;
	}
	public void setInactive(Long inactive) {
		this.inactive = inactive;
	}
	public Long getDeactive() {
		return deactive;
	}
	public void setDeactive(Long deactive) {
		this.deactive = deactive;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public InactiveDeactiveEntity(Long inactive, Long deactive,Long id) {
		super();
		this.inactive = inactive;
		this.deactive = deactive;
		this.id=id;
	}
	public InactiveDeactiveEntity() {
		super();
		
	}
	
}
