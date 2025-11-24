package com.jeje.policycompass.domain.kstartup.dto;

import java.time.LocalDate;

public record AnnouncementItem(
        String rcrt_prgs_yn,
        String aply_trgt,
        String biz_enyy,
        String biz_trgt_age,
        String prfn_matr,
        String intg_pbanc_yn,
        String biz_pbanc_nm,
        String intg_pbanc_biz_nm,
        String pbanc_ctnt,
        String supt_biz_clsfc,
        String aply_trgt_ctnt,
        String supt_regin,
        String pbanc_rcpt_bgng_dt,
        String pbanc_rcpt_end_dt,
        String pbanc_ntrp_nm,
        String sprv_inst,
        String biz_prch_dprt_nm,
        String biz_gdnc_url,
        String biz_aply_url,
        String prch_cnpl_no,
        String detl_pg_url,
        String aply_mthd_vst_rcpt_istc,
        String aply_mthd_pssr_rcpt_istc,
        String aply_mthd_fax_rcpt_istc,
        String aply_mthd_onli_rcpt_istc,
        String aply_mthd_etc_istc,
        String aply_excl_trgt_ctnt,
        String pbanc_sn
) {}