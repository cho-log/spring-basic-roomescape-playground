package roomescape.reservation;

import org.springframework.stereotype.Service;
import roomescape.auth.LoginMember;
import roomescape.member.MemberDao;

import java.util.List;

@Service
public class ReservationService {
    private ReservationDao reservationDao;
    private MemberDao memberDao;

    public ReservationService(ReservationDao reservationDao, MemberDao memberDao) {
        this.reservationDao = reservationDao;
        this.memberDao = memberDao;
    }

    public ReservationResponse save(
            ReservationRequest reservationRequest,
            LoginMember loginMember
    ) {
        String memberName = resolveMemberName(
                reservationRequest.getName(),
                loginMember
        );

        Reservation reservation = reservationDao.save(reservationRequest, memberName);

        return new ReservationResponse(reservation.getId(), reservation.getName(), reservation.getTheme().getName(), reservation.getDate(), reservation.getTime().getValue());
    }

    private String resolveMemberName(String name, LoginMember loginMember) {
        if (name == null || name.isBlank()) {
            return loginMember.name();
        }

        return memberDao.findByName(name)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "해당 이름의 회원이 존재하지 않습니다."
                        ))
                        .getName();
    }

    public void deleteById(Long id) {
        reservationDao.deleteById(id);
    }

    public List<ReservationResponse> findAll() {
        return reservationDao.findAll().stream()
                .map(it -> new ReservationResponse(it.getId(), it.getName(), it.getTheme().getName(), it.getDate(), it.getTime().getValue()))
                .toList();
    }
}
